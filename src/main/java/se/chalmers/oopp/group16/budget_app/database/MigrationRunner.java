package se.chalmers.oopp.group16.budget_app.database;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.UnaryOperator;
import javax.sql.DataSource;
import org.sqlite.Function;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;

/**
 * Brings the SQLite schema up to {@link #LATEST_VERSION}. Each migration runs at most once, and all
 * pending migrations run in one transaction so that a failure leaves the database unchanged.
 */
public class MigrationRunner {
  /** One schema version and the SQL files that bring the database up to it, run in order. */
  private record Migration(int version, List<String> files) {}

  private static final List<Migration> MIGRATIONS =
      List.of(
          migration(1, "v0001/01-create-transactions.sql"),
          migration(2, "v0002/01-create-categories.sql", "v0002/02-assign-categories.sql"),
          migration(3, "v0003/01-create-budget-limits-and-savings-goals.sql"));

  private static final int LATEST_VERSION = MIGRATIONS.getLast().version();

  private final ILogger logger;
  private final DataSource dataSource;

  public MigrationRunner(DataSource dataSource, ILogger logger) {
    this.dataSource = dataSource;
    this.logger = logger;
  }

  /** Runs every migration that the database has not seen yet. */
  public void migrate() throws SQLException, IOException {
    migrateTo(LATEST_VERSION);
  }

  /** Runs the migrations above the stored version, up to and including {@code targetVersion}. */
  void migrateTo(int targetVersion) throws SQLException, IOException {
    try (var connection = dataSource.getConnection()) {
      connection.setAutoCommit(false);
      int version;
      try {
        bootstrap(connection);
        version = readOrInitializeVersion(connection);
        if (version < 0 || version > LATEST_VERSION) {
          throw new SQLException("Unsupported schema version: " + version);
        }
        if (targetVersion < version || targetVersion > LATEST_VERSION) {
          throw new SQLException(
              "Cannot migrate from version " + version + " to " + targetVersion);
        }
        registerFunctions(connection);
        for (var migration : MIGRATIONS) {
          if (migration.version() > version && migration.version() <= targetVersion) {
            for (String file : migration.files()) {
              executeSqlFile(connection, file);
            }
          }
        }
        if (version < targetVersion) {
          try (var statement =
              connection.prepareStatement("UPDATE schema_version SET version = ? WHERE id = 1")) {
            statement.setInt(1, targetVersion);
            statement.executeUpdate();
          }
        }
        connection.commit();
      } catch (SQLException | IOException ex) {
        try {
          connection.rollback();
        } catch (SQLException rollbackError) {
          ex.addSuppressed(rollbackError);
        }
        throw ex;
      }
      if (version < targetVersion) {
        logger.debug("Migrated database from version " + version + " to " + targetVersion);
      }
    }
  }

  /** A migration whose files are paths under {@code migrations/}. */
  private static Migration migration(int version, String... files) {
    return new Migration(
        version, Arrays.stream(files).map(file -> "migrations/" + file).toList());
  }

  /**
   * Gives migration SQL Java's Unicode-aware string handling, since SQLite's trim() and lower() only
   * handle spaces and ASCII. These are only needed while migrating, so they live on this connection.
   */
  private static void registerFunctions(Connection connection) throws SQLException {
    registerStringFunction(connection, "unicode_strip", String::strip);
    registerStringFunction(connection, "unicode_lower", value -> value.toLowerCase(Locale.ROOT));
  }

  private static void registerStringFunction(
      Connection connection, String name, UnaryOperator<String> operation) throws SQLException {
    Function.create(
        connection,
        name,
        new Function() {
          @Override
          protected void xFunc() throws SQLException {
            String value = value_text(0);
            if (value == null) {
              result();
            } else {
              result(operation.apply(value));
            }
          }
        });
  }

  private void bootstrap(Connection connection) throws SQLException {
    try (var statement = connection.createStatement()) {
      statement.execute(
          """
          CREATE TABLE IF NOT EXISTS schema_version (
            id INTEGER PRIMARY KEY CHECK (id = 1),
            version INTEGER NOT NULL
          )
          """);
    }
  }

  private int readOrInitializeVersion(Connection connection) throws SQLException {
    try (var statement = connection.createStatement()) {
      try (var rows = statement.executeQuery("SELECT version FROM schema_version WHERE id = 1")) {
        if (rows.next()) {
          return rows.getInt("version");
        }
      }

      statement.executeUpdate("INSERT INTO schema_version (id, version) VALUES (1, 0)");
      return 0;
    }
  }

  static void executeSqlFile(Connection connection, String resourcePath)
      throws IOException, SQLException {
    String sql;
    try (var input = MigrationRunner.class.getResourceAsStream(resourcePath)) {
      if (input == null) {
        throw new IOException("Missing migration resource: " + resourcePath);
      }
      sql = new String(input.readAllBytes(), StandardCharsets.UTF_8);
    }

    try (var statement = connection.createStatement()) {
      // SQLite JDBC executes all statements in the file via executeUpdate.
      statement.executeUpdate(sql);
    } catch (SQLException ex) {
      throw new SQLException(
          "Failed to execute SQL file " + resourcePath + ": " + ex.getMessage(), ex);
    }
  }
}
