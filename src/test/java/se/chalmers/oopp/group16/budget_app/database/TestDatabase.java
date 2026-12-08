package se.chalmers.oopp.group16.budget_app.database;

import java.nio.file.Path;
import java.sql.SQLException;
import javax.sql.DataSource;

final class TestDatabase {
  private TestDatabase() {}

  static DataSource createTestDb(Path directory) {
    return DatabaseConfig.create(directory.resolve("test.sqlite").toString());
  }

  static void executeSql(DataSource dataSource, String... statements) throws SQLException {
    try (var connection = dataSource.getConnection();
        var statement = connection.createStatement()) {
      for (String sql : statements) {
        statement.executeUpdate(sql);
      }
    }
  }
}
