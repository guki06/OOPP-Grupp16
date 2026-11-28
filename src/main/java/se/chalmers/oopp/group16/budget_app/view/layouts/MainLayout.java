package se.chalmers.oopp.group16.budget_app.view.layouts;

import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;
import se.chalmers.oopp.group16.budget_app.Model;
import se.chalmers.oopp.group16.budget_app.Services;
import se.chalmers.oopp.group16.budget_app.navigation.NavigationModel.Page;
import se.chalmers.oopp.group16.budget_app.utils.ViewLoader;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;
import se.chalmers.oopp.group16.budget_app.view.pages.AnotherPage;
import se.chalmers.oopp.group16.budget_app.view.pages.HomePage;

public class MainLayout extends BorderPane {

  ILogger logger;
  Model model;
  Services services;

  public MainLayout(ILogger logger, Model model, Services services) {
    this.logger = logger;
    this.model = model;
    this.services = services;
    ViewLoader.loadComponent(this, getClass().getResource("MainLayout.fxml"));
  }

  @FXML
  private void initialize() {
    model
        .nav()
        .onCurrentPageChange(
            page -> {
              setCenter(getPage(page));
            });

    var currPage = model.nav().getCurrentPage();
    setCenter(getPage(currPage));
  }

  @FXML
  private void showHomePage() {
    services.nav().goToPage(Page.HomePage);
  }

  @FXML
  private void showAnotherPage() {
    services.nav().goToPage(Page.AnotherPage);
  }

  private Parent getPage(Page p) {
    return switch (p) {
      case Page.HomePage -> new HomePage(logger, model, services);
      case Page.AnotherPage -> new AnotherPage(logger, model, services);
    };
  }
}
