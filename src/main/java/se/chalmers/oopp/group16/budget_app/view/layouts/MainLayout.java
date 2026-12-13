package se.chalmers.oopp.group16.budget_app.view.layouts;

import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;
import se.chalmers.oopp.group16.budget_app.model.Model;
import se.chalmers.oopp.group16.budget_app.model.navigation.NavigationModel.Page;
import se.chalmers.oopp.group16.budget_app.service.Services;
import se.chalmers.oopp.group16.budget_app.utils.ViewLoader;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;
import se.chalmers.oopp.group16.budget_app.view.pages.BudgetPage;
import se.chalmers.oopp.group16.budget_app.view.pages.HomePage;
import se.chalmers.oopp.group16.budget_app.view.pages.SavingsPage;
import se.chalmers.oopp.group16.budget_app.view.pages.StatisticsPage;
import se.chalmers.oopp.group16.budget_app.view.pages.TransactionsPage;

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
  private void showSavingsPage() {
    services.nav().goToPage(Page.SavingsPage);
  }

  @FXML
  private void showStatisticsPage() {
    services.nav().goToPage(Page.StatisticsPage);
  }

  @FXML
  private void showBudgetPage() {
    services.nav().goToPage(Page.BudgetPage);
  }

  @FXML
  private void showTransactionsPage() {
    services.nav().goToPage(Page.TransactionsPage);
  }

  private Parent getPage(Page p) {
    return switch (p) {
      case Page.HomePage -> new HomePage(logger, model, services);
      case Page.BudgetPage -> new BudgetPage(logger, model, services);
      case Page.SavingsPage -> new SavingsPage(logger, model, services);
      case Page.StatisticsPage -> new StatisticsPage(logger, model, services);
      case Page.TransactionsPage -> new TransactionsPage(logger, model, services);
    };
  }
}
