package se.chalmers.oopp.group16.budget_app.view.controls;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import se.chalmers.oopp.group16.budget_app.model.Model;
import se.chalmers.oopp.group16.budget_app.model.Model.Page;

public class SideNav extends VBox {

  Model model;

  Button link1 = new Button("Home page");
  Button link2 = new Button("Another page");

  public SideNav(Model model) {
    super(20);
    this.model = model;

    link1.setOnAction(
        event -> {
          model.setCurrentPage(Page.HomePage);
        });

    link2.setOnAction(
        event -> {
          model.setCurrentPage(Page.AnotherPage);
        });

    setAlignment(Pos.TOP_LEFT);
    setPadding(new Insets(12));

    getChildren().addAll(link1, link2);
  }
}
