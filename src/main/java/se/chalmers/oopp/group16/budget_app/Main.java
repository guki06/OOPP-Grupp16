package se.chalmers.oopp.group16.budget_app;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import se.chalmers.oopp.group16.budget_app.model.Model;
import se.chalmers.oopp.group16.budget_app.model.Model.Page;
import se.chalmers.oopp.group16.budget_app.view.scenes.MainScene;

public class Main extends Application {

  Model model;

  @Override
  public void init() throws Exception {
    super.init();
    this.model = new Model(Page.HomePage);
  }

  @Override
  public void start(Stage stage) {
    Scene mainScene = new MainScene(model);

    stage.setTitle("Budget App - JavaFX Test");
    stage.setScene(mainScene);
    stage.show();
  }

  public static void main(String[] args) {
    launch(args);
  }
}
