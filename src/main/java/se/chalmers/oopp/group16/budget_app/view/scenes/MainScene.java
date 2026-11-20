package se.chalmers.oopp.group16.budget_app.view.scenes;

import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import se.chalmers.oopp.group16.budget_app.model.Model;
import se.chalmers.oopp.group16.budget_app.model.Model.Page;
import se.chalmers.oopp.group16.budget_app.view.controls.SideNav;
import se.chalmers.oopp.group16.budget_app.view.pages.AbstractPage;
import se.chalmers.oopp.group16.budget_app.view.pages.AnotherPage;
import se.chalmers.oopp.group16.budget_app.view.pages.HomePage;

public class MainScene extends Scene {

  Model model;

  HBox layout = new HBox(20);
  Node sideNav;
  AbstractPage currentPage;

  public MainScene(Model model) {
    super(new Pane(), 500, 350);

    this.model = model;
    sideNav = new SideNav(model);

    currentPage = getCurrentPage();

    model.onPagination(
        newPage -> {
          currentPage = getPage(newPage);
          buildLayout();
        });

    buildLayout();

    setRoot(layout);
  }

  private void buildLayout() {
    this.layout.getChildren().setAll(sideNav, currentPage);
  }

  private AbstractPage getCurrentPage() {
    Page p = model.getCurrentPage();
    return getPage(p);
  }

  private AbstractPage getPage(Page p) {
    switch (p) {
      case Page.HomePage:
        return new HomePage(model);
      case Page.AnotherPage:
        return new AnotherPage(model);
      default:
        throw new Error("Unrecognized page: Page." + p.toString());
    }
  }
}
