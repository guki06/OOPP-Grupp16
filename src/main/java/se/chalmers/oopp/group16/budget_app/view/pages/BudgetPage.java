package se.chalmers.oopp.group16.budget_app.view.pages;

import java.time.YearMonth;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.CategoryCatalog;
import se.chalmers.oopp.group16.budget_app.model.budget.Budget;
import se.chalmers.oopp.group16.budget_app.model.budget.BudgetLimit;
import se.chalmers.oopp.group16.budget_app.repository.PersistenceException;
import se.chalmers.oopp.group16.budget_app.service.Services;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;
import se.chalmers.oopp.group16.budget_app.utils.observers.Subscription;
import se.chalmers.oopp.group16.budget_app.view.utils.MoneyFormatter;
import se.chalmers.oopp.group16.budget_app.view.utils.ViewLoader;
import se.chalmers.oopp.group16.budget_app.view.components.CategoryPicker;

/** Controller for the budget page. Spending per limit is calculated by {@link Budget}. */
public class BudgetPage extends AnchorPane {
  private final ILogger logger;
  private final Services services;
  private Budget budget;

  @FXML private CategoryPicker categoryPicker;
  @FXML private TextField limitField;
  @FXML private Label message;
  @FXML private VBox limitsList;
  private Subscription budgetSubscription;

  public BudgetPage(ILogger logger, Services services) {
    this.logger = logger;
    this.services = services;
    ViewLoader.loadComponent(this, getClass().getResource("BudgetPage.fxml"));
  }

  @FXML
  private void initialize() {
    sceneProperty()
        .addListener(
            (property, oldScene, newScene) -> {
              if (newScene == null) {
                dispose();
              } else if (oldScene == null) {
                subscribeAndRefresh();
              }
            });
  }

  private void subscribeAndRefresh() {
    CategoryCatalog categories;
    try {
      budget = services.budget().loadBudget();
      categories = services.categories().loadCatalog();
    } catch (PersistenceException ex) {
      logger.error("Could not load the budget: " + ex.getMessage());
      message.setText("Could not load the budget. Please try again.");
      return;
    }
    categoryPicker.connect(
        categories, name -> services.categories().findOrCreate(categories, name));
    budgetSubscription = budget.onChange(this::refreshLimits);
    refreshLimits();
  }

  private void dispose() {
    if (budgetSubscription != null) {
      budgetSubscription.unsubscribe();
      budgetSubscription = null;
    }
  }

  @FXML
  private void handleSaveLimit() {
    if (budget == null) {
      return;
    }
    try {
      services.budget().setLimit(budget, categoryPicker.getCategoryName(), limitField.getText());
      categoryPicker.clear();
      limitField.clear();
      message.setText("The limit is saved.");
    } catch (IllegalArgumentException ex) {
      message.setText(ex.getMessage());
    } catch (PersistenceException ex) {
      message.setText("Could not save the limit. Please try again.");
    }
  }

  private void refreshLimits() {
    limitsList.getChildren().clear();
    if (budget.getLimits().isEmpty()) {
      limitsList.getChildren().add(new Label("No category limits have been added."));
      return;
    }
    YearMonth month = YearMonth.now();
    for (BudgetLimit limit : budget.getLimits()) {
      limitsList.getChildren().add(createLimitRow(limit, budget.getSpent(limit.category(), month)));
    }
  }

  private void removeLimit(BudgetLimit limit) {
    try {
      services.budget().removeLimit(budget, limit.category());
      message.setText("");
    } catch (PersistenceException ex) {
      message.setText("Could not remove the limit. Please try again.");
    }
  }

  private HBox createLimitRow(BudgetLimit limit, Amount spent) {
    String name = limit.category().name();
    Amount remaining = limit.remaining(spent);
    String state =
        limit.isReached(spent)
            ? " · Limit reached"
            : " · " + MoneyFormatter.format(remaining) + " kr left";
    var status =
        new Label(
            name
                + " — "
                + MoneyFormatter.format(spent)
                + " / "
                + MoneyFormatter.format(limit.limit())
                + " kr"
                + state);
    if (limit.isReached(spent)) {
      status.getStyleClass().add("limit-reached");
    }

    var removeButton = new Button("Remove");
    removeButton.setAccessibleText("Remove limit for " + name);
    removeButton.setOnAction(event -> removeLimit(limit));
    return new HBox(10, status, removeButton);
  }
}
