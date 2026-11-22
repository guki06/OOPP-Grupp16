package se.chalmers.oopp.group16.budget_app.view.pages;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import se.chalmers.oopp.group16.budget_app.Controllers;
import se.chalmers.oopp.group16.budget_app.Model;

public class AnotherPage extends AbstractPage {

  VBox layout = new VBox(10);
  Label lbl = new Label("This is another page");

  public AnotherPage(Model model, Controllers controllers) {
    super(model, controllers);

    layout.setPadding(new Insets(12));

    layout.getChildren().setAll(lbl);
    getChildren().add(layout);
  }
}
