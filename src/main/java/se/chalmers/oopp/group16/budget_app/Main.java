package se.chalmers.oopp.group16.budget_app;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import se.chalmers.oopp.group16.budget_app.navigation.NavigationController;
import se.chalmers.oopp.group16.budget_app.view.scenes.MainScene;

public class Main extends Application {

  private final Model model;
  private final NavigationController navController;

  public Main() {
    this.model = Model.defaultModel();
    this.navController = new NavigationController(model.nav());
  }

  @Override
  public void init() throws Exception {
    super.init();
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
