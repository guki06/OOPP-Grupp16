package se.chalmers.oopp.group16.budget_app.database;

import javax.sql.DataSource;
import org.sqlite.SQLiteConfig;
import org.sqlite.SQLiteDataSource;

public class DatabaseConfig {
  public static final String DEFAULT_PATH = "data/db.sqlite";

  private DatabaseConfig() {}

  public static DataSource create(String path) {
    var config = new SQLiteConfig();

    config.enforceForeignKeys(true);
    config.setBusyTimeout(5000);

    var dataSource = new SQLiteDataSource(config);
    dataSource.setUrl("jdbc:sqlite:" + path);

    return dataSource;
  }
}
