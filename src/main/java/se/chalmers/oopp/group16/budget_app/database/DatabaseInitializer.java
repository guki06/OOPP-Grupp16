package se.chalmers.oopp.group16.budget_app.database;

import java.sql.SQLException;
import javax.sql.DataSource;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;

public class DatabaseInitializer {

  private final ILogger logger;
  private final DataSource dataSource;

  public DatabaseInitializer(DataSource dataSource, ILogger logger) {
    this.dataSource = dataSource;
    this.logger = logger;
  }

  public void initialize() {
    String sql =
        """
      CREATE TABLE IF NOT EXISTS incomes (
        description TEXT NOT NULL,
        amount INTEGER NOT NULL,
        date TEXT NOT NULL,
        category TEXT NOT NULL
      );

      CREATE TABLE IF NOT EXISTS expenses (
        description TEXT NOT NULL,
        amount INTEGER NOT NULL,
        date TEXT NOT NULL,
        category TEXT NOT NULL
      );
    """;

    try (var conn = dataSource.getConnection();
        var stmt = conn.createStatement()) {
      logger.debug("Executing SQL:\n" + sql);
      stmt.execute(sql);
      logger.debug("Done");
    } catch (SQLException ex) {
      logger.error("Failed to create sqlite tables: " + ex.getMessage());
    }
  }
}
