package se.chalmers.oopp.group16.budget_app.view.pages;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import se.chalmers.oopp.group16.budget_app.model.Model;

public class HomePage extends Control {

  Model model;

  public HomePage(Model model) {
    this.model = model;
  }

  public Node build() {
    HBox layout = new HBox(10);

    Label lbl = new Label("This is the home page!");
    Button btn = new Button("This button takes you to another page");

    layout.getChildren().addAll(lbl, btn);

    return btn;
  }
}
