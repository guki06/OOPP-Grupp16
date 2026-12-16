package se.chalmers.oopp.group16.budget_app.database;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import se.chalmers.oopp.group16.budget_app.model.Category;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;

/**
 * Brings the SQLite schema up to {@link #LATEST_VERSION}. Each migration runs at most once, and all
 * pending migrations run in one transaction so that a failure leaves the database unchanged.
 */
public class MigrationRunner {
  private static final int LATEST_VERSION = 3;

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
        if (version < 1 && targetVersion >= 1) {
          executeSqlFile(connection, "migrations/v0001/01-create-transactions.sql");
        }
        if (version < 2 && targetVersion >= 2) {
          migrateCategories(connection);
        }
        if (version < 3 && targetVersion >= 3) {
          executeSqlFile(
              connection, "migrations/v0003/01-create-budget-limits-and-savings-goals.sql");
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

  private void migrateCategories(Connection connection) throws SQLException, IOException {
    executeSqlFile(connection, "migrations/v0002/01-create-categories.sql");

    try (var statement = connection.createStatement();
        var insertCategory =
            connection.prepareStatement(
                """
                INSERT INTO categories (name, name_key) VALUES (?, ?)
                ON CONFLICT(name_key) DO NOTHING
                """);
        var assignCategory =
            connection.prepareStatement(
                """
                UPDATE transactions
                SET category_id = (SELECT id FROM categories WHERE name_key = ?)
                WHERE id = ?
                """)) {
      // The first transaction ID in each category determines the display spelling.
      try (var rows = statement.executeQuery("SELECT id, category FROM transactions ORDER BY id")) {
        while (rows.next()) {
          String name = rows.getString("category");
          if (name.isBlank()) {
            continue;
          }
          var category = Category.of(name);
          insertCategory.setString(1, category.name());
          insertCategory.setString(2, category.matchingKey());
          insertCategory.addBatch();
          assignCategory.setString(1, category.matchingKey());
          assignCategory.setLong(2, rows.getLong("id"));
          assignCategory.addBatch();
        }
      }
      insertCategory.executeBatch();
      assignCategory.executeBatch();
      statement.executeUpdate("ALTER TABLE transactions DROP COLUMN category");
    }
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
