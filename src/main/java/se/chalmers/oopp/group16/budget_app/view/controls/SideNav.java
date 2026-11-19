package se.chalmers.oopp.group16.budget_app.view.controls;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import se.chalmers.oopp.group16.budget_app.model.Model;

public class SideNav extends Control {

  Model model;

  public SideNav(Model model) {
    this.model = model;
  }

  public Node build() {
    Label msg1 = new Label("Detta är en sidomeny");
    Label msg2 = new Label("Den kan ha flera element i sig");
    Label msg3 = new Label("Här är 3 exempel");

    Button button = new Button("Klicka här");

    button.setOnAction(event -> {
      msg3.setText("Du klickade på knappen!");
    });

    VBox layout = new VBox(20);
    layout.setAlignment(Pos.TOP_LEFT);
    layout.setPadding(new Insets(12));

    layout.getChildren().addAll(msg1, msg2, msg3, button);

    return layout;
  }
}
