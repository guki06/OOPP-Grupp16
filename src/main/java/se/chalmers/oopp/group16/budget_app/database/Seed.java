package se.chalmers.oopp.group16.budget_app.database;

import java.nio.file.Files;
import java.nio.file.Path;
import se.chalmers.oopp.group16.budget_app.utils.logger.LoggerFactory;

/** Replaces the local database with sample data. Run it on its own to get a demo database. */
public class Seed {
  public static void main(String[] args) throws Exception {
    var path = DatabaseConfig.DEFAULT_PATH;
    Files.deleteIfExists(Path.of(path));
    Files.deleteIfExists(Path.of(path + "-journal"));
    Files.deleteIfExists(Path.of(path + "-wal"));
    Files.deleteIfExists(Path.of(path + "-shm"));
    Files.createDirectories(Path.of(path).getParent());
    var dataSource = DatabaseConfig.create(path);
    new MigrationRunner(dataSource, LoggerFactory.createStdoutLogger()).migrate();
    try (var connection = dataSource.getConnection()) {
      connection.setAutoCommit(false);
      MigrationRunner.executeSqlFile(connection, "seed.sql");
      connection.commit();
    }
  }
}
