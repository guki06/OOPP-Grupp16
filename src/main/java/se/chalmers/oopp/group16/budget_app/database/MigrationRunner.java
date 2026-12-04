package se.chalmers.oopp.group16.budget_app.database;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;

public class MigrationRunner {

  private final ILogger logger;
  private final DataSource dataSource;

  public MigrationRunner(DataSource dataSource, ILogger logger) {
    this.dataSource = dataSource;
    this.logger = logger;
  }

  public void migrate() throws SQLException, IOException {
    try (var connection = dataSource.getConnection()) {
      connection.setAutoCommit(false);
      int version;
      try {
        bootstrap(connection);
        version = readOrInitializeVersion(connection);
        if (version == 0) {
          executeSqlFile(connection, "migrations/v0001/01-create-transactions.sql");
          try (var statement = connection.createStatement()) {
            statement.executeUpdate("UPDATE schema_version SET version = 1 WHERE id = 1");
          }
        } else if (version != 1) {
          throw new SQLException("Unsupported schema version: " + version);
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
      if (version == 0) {
        logger.debug("Applied database migration 1");
      }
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
