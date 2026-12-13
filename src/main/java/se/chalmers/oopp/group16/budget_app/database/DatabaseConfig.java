package se.chalmers.oopp.group16.budget_app.database;

import javax.sql.DataSource;
import org.sqlite.SQLiteConfig;
import org.sqlite.SQLiteDataSource;

/** Creates the SQLite data source. */
public class DatabaseConfig {
  /** Where the application keeps its database, relative to the working directory. */
  public static final String DEFAULT_PATH = "data/db.sqlite";

  private DatabaseConfig() {}

  /** A data source for the SQLite file at {@code path}, which is created if it does not exist. */
  public static DataSource create(String path) {
    var config = new SQLiteConfig();

    config.enforceForeignKeys(true);
    config.setBusyTimeout(5000);

    var dataSource = new SQLiteDataSource(config);
    dataSource.setUrl("jdbc:sqlite:" + path);

    return dataSource;
  }
}
