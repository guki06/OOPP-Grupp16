package se.chalmers.oopp.group16.budget_app;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javax.sql.DataSource;
import se.chalmers.oopp.group16.budget_app.database.DatabaseConfig;
import se.chalmers.oopp.group16.budget_app.database.MigrationRunner;
import se.chalmers.oopp.group16.budget_app.database.jdbc.JdbcBudgetLimitRepository;
import se.chalmers.oopp.group16.budget_app.database.jdbc.JdbcCategoryRepository;
import se.chalmers.oopp.group16.budget_app.database.jdbc.JdbcSavingsGoalRepository;
import se.chalmers.oopp.group16.budget_app.database.jdbc.JdbcTransactionRepository;
import se.chalmers.oopp.group16.budget_app.model.Model;
import se.chalmers.oopp.group16.budget_app.service.Services;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;
import se.chalmers.oopp.group16.budget_app.utils.logger.LoggerFactory;
import se.chalmers.oopp.group16.budget_app.view.layouts.MainLayout;

/**
 * Starts the application: migrates the database, loads the stored data into the {@link Model},
 * wires the services and shows the main window.
 */
public class Main extends Application {

  private final ILogger logger;
  private Model model;
  private Services services;
  private final DataSource dataSource;

  public Main() {
    logger = LoggerFactory.createStdoutLogger();
    dataSource = DatabaseConfig.create(DatabaseConfig.DEFAULT_PATH);
  }

  @Override
  public void init() throws Exception {
    super.init();
    new MigrationRunner(dataSource, logger).migrate();
    var transactions = new JdbcTransactionRepository(dataSource);
    var limits = new JdbcBudgetLimitRepository(dataSource);
    var goals = new JdbcSavingsGoalRepository(dataSource);
    model = Model.defaultModel(transactions.findAll(), limits.findAll(), goals.findAll());
    services =
        new Services(
            model, transactions, new JdbcCategoryRepository(dataSource), limits, goals, logger);
  }

  @Override
  public void start(Stage stage) {
    var layout = new MainLayout(logger, model, services);
    var scene = new Scene(layout);
    scene.getStylesheets().add(Main.class.getResource("view/styles/app.css").toExternalForm());
    stage.setScene(scene);
    stage.setTitle("Budget App");
    stage.show();
  }

  public static void main(String[] args) {
    launch(args);
  }
}
