
package se.chalmers.oopp.group16.budget_app;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;
import javafx.geometry.Insets;

public class Main extends Application {

  @Override
  public void start(Stage stage) {

    Label title = new Label("Welcome to Budget App!");
    Label message = new Label("JavaFX fungerar!");

    Button button = new Button("Klicka här");

    button.setOnAction(event -> {
      message.setText("Du klickade på knappen!");
    });

    VBox layout = new VBox(20);
    layout.setAlignment(Pos.CENTER);
    layout.setPadding(new Insets(20));

    layout.getChildren().addAll(
            title,
            message,
            button
    );

    Scene scene = new Scene(layout, 500, 350);

    stage.setTitle("Budget App - JavaFX Test");
    stage.setScene(scene);
    stage.show();
  }

  public static void main(String[] args) {
    launch(args);
  }
}
