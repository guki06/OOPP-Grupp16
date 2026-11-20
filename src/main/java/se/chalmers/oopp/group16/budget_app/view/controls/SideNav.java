package se.chalmers.oopp.group16.budget_app.view.controls;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import se.chalmers.oopp.group16.budget_app.Controllers;
import se.chalmers.oopp.group16.budget_app.Model;
import se.chalmers.oopp.group16.budget_app.navigation.NavigationModel.Page;

public class SideNav extends VBox {
  Button link1 = new Button("Home page");
  Button link2 = new Button("Another page");

  public SideNav(Model model, Controllers controllers) {
    super(20);

    link1.setOnAction(
        event -> {
          controllers.nav().goToPage(Page.HomePage);
        });

    link2.setOnAction(
        event -> {
          controllers.nav().goToPage(Page.AnotherPage);
        });

    setAlignment(Pos.TOP_LEFT);
    setPadding(new Insets(12));

    getChildren().addAll(link1, link2);
  }
}
