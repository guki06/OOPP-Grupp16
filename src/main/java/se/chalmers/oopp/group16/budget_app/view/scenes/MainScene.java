package se.chalmers.oopp.group16.budget_app.view.scenes;

import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import se.chalmers.oopp.group16.budget_app.Controllers;
import se.chalmers.oopp.group16.budget_app.Model;
import se.chalmers.oopp.group16.budget_app.navigation.NavigationModel.Page;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;
import se.chalmers.oopp.group16.budget_app.view.controls.SideNav;
import se.chalmers.oopp.group16.budget_app.view.pages.AbstractPage;
import se.chalmers.oopp.group16.budget_app.view.pages.AnotherPage;
import se.chalmers.oopp.group16.budget_app.view.pages.HomePage.HomePage;

public class MainScene extends Scene {

  ILogger logger;
  Model model;
  Controllers controllers;

  HBox layout = new HBox(20);
  Node sideNav;
  AbstractPage currentPage;

  public MainScene(ILogger logger, Model model, Controllers controllers) {
    super(new Pane(), 500, 350);

    this.logger = logger;
    this.model = model;
    this.controllers = controllers;

    sideNav = new SideNav(model, controllers);
    currentPage = getCurrentPage();

    model
        .nav()
        .onPagination(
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
    Page p = model.nav().getCurrentPage();
    return getPage(p);
  }

  private AbstractPage getPage(Page p) {
    switch (p) {
      case Page.HomePage:
        return new HomePage(logger, model, controllers);
      case Page.AnotherPage:
        return new AnotherPage(model, controllers);
      default:
        throw new Error("Unrecognized page: Page." + p.toString());
    }
  }
}
