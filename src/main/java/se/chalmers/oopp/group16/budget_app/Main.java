package se.chalmers.oopp.group16.budget_app;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javax.sql.DataSource;
import se.chalmers.oopp.group16.budget_app.database.DatabaseConfig;
import se.chalmers.oopp.group16.budget_app.database.DatabaseInitializer;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;
import se.chalmers.oopp.group16.budget_app.utils.logger.LoggerFactory;
import se.chalmers.oopp.group16.budget_app.view.layouts.MainLayout;

public class Main extends Application {

  private final ILogger logger;
  private final Model model;
  private final Services services;
  private final DataSource dataSource;

  public Main() {
    logger = LoggerFactory.createStdoutLogger();
    model = Model.defaultModel(logger);
    services = new Services(model, logger);
    dataSource = DatabaseConfig.create("data/db.sqlite");
  }

  @Override
  public void init() throws Exception {
    super.init();
    new DatabaseInitializer(dataSource, logger).initialize();
  }

  @Override
  public void start(Stage stage) {
    var layout = new MainLayout(logger, model, services);
    var scene = new Scene(layout);
    stage.setScene(scene);
    stage.setTitle("Budget App - JavaFX Test");
    stage.show();
  }

  public static void main(String[] args) {
    launch(args);
  }
}
