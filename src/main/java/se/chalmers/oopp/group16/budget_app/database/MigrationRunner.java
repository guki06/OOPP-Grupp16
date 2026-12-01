package se.chalmers.oopp.group16.budget_app.database;

import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;

import javax.sql.DataSource;
import java.sql.SQLException;

public class MigrationRunner {
  private final DataSource dataSource;
  private final ILogger logger;

  public MigrationRunner(DataSource dataSource, ILogger logger) {
    this.dataSource = dataSource;
    this.logger = logger;
  }

  public void migrate() throws SQLException {
    // Obtain a connection.
    // Check migration history
    // Apply pending migrations
  }

}
