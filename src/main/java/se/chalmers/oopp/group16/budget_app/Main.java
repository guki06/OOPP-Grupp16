package se.chalmers.oopp.group16.budget_app;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import se.chalmers.oopp.group16.budget_app.controller.NavigationController;
import se.chalmers.oopp.group16.budget_app.model.Model;
import se.chalmers.oopp.group16.budget_app.view.scenes.MainScene;

public class Main extends Application {

  Model model;
  NavigationController navController;

  @Override
  public void init() throws Exception {
    super.init();
    this.model = Model.defaultModel();
    this.navController = new NavigationController(model);
  }

  @Override
  public void start(Stage stage) {
    Scene mainScene = new MainScene(model, navController);

    stage.setTitle("Budget App - JavaFX Test");
    stage.setScene(mainScene);
    stage.show();
  }

  public static void main(String[] args) {
    launch(args);
  }
}
