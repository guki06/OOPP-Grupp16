package se.chalmers.oopp.group16.budget_app.view.controls;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import se.chalmers.oopp.group16.budget_app.Model;
import se.chalmers.oopp.group16.budget_app.navigation.NavigationController;
import se.chalmers.oopp.group16.budget_app.navigation.NavigationModel.Page;

public class SideNav extends VBox {

  Model model;
  NavigationController navController;

  Button link1 = new Button("Home page");
  Button link2 = new Button("Another page");

  public SideNav(Model model, NavigationController navController) {
    super(20);
    this.model = model;
    this.navController = navController;

    link1.setOnAction(
        event -> {
          navController.goToPage(Page.HomePage);
        });

    link2.setOnAction(
        event -> {
          navController.goToPage(Page.AnotherPage);
        });

    setAlignment(Pos.TOP_LEFT);
    setPadding(new Insets(12));

    getChildren().addAll(link1, link2);
  }
}
