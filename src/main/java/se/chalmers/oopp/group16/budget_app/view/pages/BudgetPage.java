package se.chalmers.oopp.group16.budget_app.view.pages;

import java.util.Map;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import se.chalmers.oopp.group16.budget_app.model.Category;
import se.chalmers.oopp.group16.budget_app.model.Model;
import se.chalmers.oopp.group16.budget_app.model.budget.BudgetModel;
import se.chalmers.oopp.group16.budget_app.service.Services;
import se.chalmers.oopp.group16.budget_app.utils.ViewLoader;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;
import se.chalmers.oopp.group16.budget_app.utils.observers.Subscription;

public class BudgetPage extends AnchorPane {
  ILogger logger;
  Model model;
  Services services;
  @FXML private TextField categoryField;
  @FXML private TextField limitField;
  @FXML private Label message;
  @FXML private VBox limitsList;
  private Subscription expensesSubscription;

  public BudgetPage(ILogger logger, Model model, Services services) {
    this.logger = logger;
    this.model = model;
    this.services = services;
    ViewLoader.loadComponent(this, getClass().getResource("BudgetPage.fxml"));
  }

  @FXML
  private void initialize() {
    refreshLimits();
    sceneProperty()
        .addListener(
            (property, oldScene, newScene) -> {
              if (newScene == null) {
                if (expensesSubscription != null) {
                  expensesSubscription.unsubscribe();
                  expensesSubscription = null;
                }
              } else if (oldScene == null) {
                expensesSubscription =
                    model.budget().onRecentExpensesChange(expenses -> refreshLimits());
                refreshLimits();
              }
            });
  }

  @FXML
  private void handleSaveLimit() {
    Category category;
    try {
      category = new Category(categoryField.getText());
    } catch (IllegalArgumentException ex) {
      message.setText("Ange en kategori.");
      return;
    }
    String limitText = limitField.getText() == null ? "" : limitField.getText().trim();
    try {
      int limit = Integer.parseInt(limitText);
      if (limit <= 0) {
        message.setText("Limits must be bigger than 0 kr.");
        return;
      }
      services.budget().setCategoryLimit(category, limit);
      categoryField.clear();
      limitField.clear();
      message.setText("The limit is saved.");
      refreshLimits();
    } catch (NumberFormatException exception) {
      message.setText("The limit must be a whole number.");
    }
  }

  private void refreshLimits() {
    limitsList.getChildren().clear();
    Map<Category, Integer> limits = services.budget().getCategoryLimits();
    if (limits.isEmpty()) {
      limitsList.getChildren().add(new Label("No category limits have been added."));
      return;
    }

    limits.forEach(
        (category, limit) -> {
          long spent =
              model.budget().getRecentExpenses().stream()
                  .filter(expense -> category.equals(expense.category()))
                  .mapToLong(BudgetModel.RecentExpense::amount)
                  .sum();
          boolean reached = spent >= limit;
          var status =
              new Label(
                  category.name()
                      + " — "
                      + spent
                      + " / "
                      + limit
                      + " kr"
                      + (reached ? " · Limit reached" : " · " + (limit - spent) + " kr left"));
          if (reached) {
            status.setStyle("-fx-text-fill: #b00020; -fx-font-weight: bold;");
          }

          var removeButton = new Button("Remove");
          removeButton.setAccessibleText("Remove limit for " + category.name());
          removeButton.setOnAction(
              event -> {
                services.budget().removeCategoryLimit(category);
                refreshLimits();
              });
          limitsList.getChildren().add(new HBox(10, status, removeButton));
        });
  }
}
