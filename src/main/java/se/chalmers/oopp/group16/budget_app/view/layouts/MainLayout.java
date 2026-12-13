package se.chalmers.oopp.group16.budget_app.view.layouts;

import java.util.Map;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Button;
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

  @FXML private Button homeButton;
  @FXML private Button budgetButton;
  @FXML private Button savingsButton;
  @FXML private Button statisticsButton;
  @FXML private Button transactionsButton;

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
              markActive(page);
            });

    var currPage = model.nav().getCurrentPage();
    setCenter(getPage(currPage));
    markActive(currPage);
  }

  /** Highlights the navigation button of the page that is shown. */
  private void markActive(Page page) {
    var buttons =
        Map.of(
            Page.HomePage, homeButton,
            Page.BudgetPage, budgetButton,
            Page.SavingsPage, savingsButton,
            Page.StatisticsPage, statisticsButton,
            Page.TransactionsPage, transactionsButton);
    buttons.forEach(
        (buttonPage, button) -> {
          button.getStyleClass().remove("active");
          if (buttonPage == page) {
            button.getStyleClass().add("active");
          }
        });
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
