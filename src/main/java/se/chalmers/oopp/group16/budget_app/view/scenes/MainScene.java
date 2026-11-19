package se.chalmers.oopp.group16.budget_app.view.scenes;

import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.layout.HBox;
import se.chalmers.oopp.group16.budget_app.model.Model;
import se.chalmers.oopp.group16.budget_app.model.Model.Page;
import se.chalmers.oopp.group16.budget_app.view.controls.SideNav;
import se.chalmers.oopp.group16.budget_app.view.pages.HomePage;

public class MainScene {

  Model model;

  public MainScene(Model model) {
    this.model = model;
  }

  public Scene build() {
    HBox layout = new HBox(20);

    Node sideNav = new SideNav(model).build();
    Node currentPage = getCurrentPage();

    layout.getChildren().addAll(sideNav, currentPage);

    Scene scene = new Scene(layout, 500, 350);
    return scene;
  }

  private Node getCurrentPage() {
    Page p = model.getCurrentPage();
    switch (p) {
      case HomePage:
        return new HomePage(model);
      default:
        throw new Error("Unrecognized page " + p.getDeclaringClass());
    }
  }
}
