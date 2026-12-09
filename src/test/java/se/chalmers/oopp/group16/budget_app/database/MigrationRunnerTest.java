package se.chalmers.oopp.group16.budget_app.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static se.chalmers.oopp.group16.budget_app.database.TestDatabase.createTestDb;
import static se.chalmers.oopp.group16.budget_app.database.TestDatabase.executeSql;

import java.nio.file.Path;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import se.chalmers.oopp.group16.budget_app.utils.logger.LoggerFactory;

class MigrationRunnerTest {
  @TempDir Path tempDir;

  private DataSource dataSource;
  private MigrationRunner runner;

  @BeforeEach
  void setUp() {
    dataSource = createTestDb(tempDir);
    runner = new MigrationRunner(dataSource, LoggerFactory.createVoidLogger());
  }

  @Test
  void migratesBlankDatabase() throws Exception {
    runner.migrate();

    assertTrue(schemaVersion() > 0);
  }

  @Test
  void migratesFromStoredVersionZero() throws Exception {
    storeSchemaVersion(0);

    runner.migrate();

    assertTrue(schemaVersion() > 0);
  }

  @Test
  void rerunningMigrationPreservesVersion() throws Exception {
    runner.migrate();
    int currentVersion = schemaVersion();

    runner.migrate();

    assertEquals(currentVersion, schemaVersion());
  }

  @Test
  void rejectsUnsupportedSchemaVersion() throws Exception {
    storeSchemaVersion(-1);

    assertThrows(SQLException.class, runner::migrate);

    assertEquals(-1, schemaVersion());
  }

  private void storeSchemaVersion(int version) throws SQLException {
    executeSql(
        dataSource,
        "CREATE TABLE schema_version (id INTEGER PRIMARY KEY, version INTEGER NOT NULL)",
        "INSERT INTO schema_version (id, version) VALUES (1, " + version + ")");
  }

  private int schemaVersion() throws SQLException {
    try (var connection = dataSource.getConnection();
        var statement = connection.createStatement();
        var rows = statement.executeQuery("SELECT version FROM schema_version WHERE id = 1")) {
      assertTrue(rows.next(), "Expected a stored schema version");
      return rows.getInt(1);
    }
  }
}
