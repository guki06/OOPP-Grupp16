package se.chalmers.oopp.group16.budget_app;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;
import se.chalmers.oopp.group16.budget_app.utils.logger.LoggerFactory;
import se.chalmers.oopp.group16.budget_app.view.scenes.MainScene;

public class Main extends Application {

  private ILogger logger;
  private final Model model;
  private final Controllers controllers;

  public Main() {
    logger = LoggerFactory.createStdoutLogger();
    model = Model.defaultModel(logger);
    controllers = new Controllers(model);
  }

  @Override
  public void init() throws Exception {
    super.init();
  }

  @Override
  public void start(Stage stage) {
    Scene mainScene = new MainScene(logger, model, controllers);

    stage.setTitle("Budget App - JavaFX Test");
    stage.setScene(mainScene);
    stage.show();
  }

  public static void main(String[] args) {
    launch(args);
  }
}
