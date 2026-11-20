package se.chalmers.oopp.group16.budget_app.view.pages;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import se.chalmers.oopp.group16.budget_app.Model;
import se.chalmers.oopp.group16.budget_app.navigation.NavigationController;
import se.chalmers.oopp.group16.budget_app.navigation.NavigationModel.Page;

public class HomePage extends AbstractPage {

  HBox layout = new HBox(10);
  Label lbl = new Label("This is the home page!");
  Button btn = new Button("This button takes you to another page");

  public HomePage(Model model, NavigationController navController) {
    super(model);

    btn.setOnAction(
        event -> {
          navController.goToPage(Page.AnotherPage);
        });

    layout.getChildren().addAll(lbl, btn);
    getChildren().add(layout);
  }
}
