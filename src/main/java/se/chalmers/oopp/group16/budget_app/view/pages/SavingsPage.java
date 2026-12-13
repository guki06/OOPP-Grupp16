package se.chalmers.oopp.group16.budget_app.view.pages;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import se.chalmers.oopp.group16.budget_app.model.Model;
import se.chalmers.oopp.group16.budget_app.model.savings.SavingsGoal;
import se.chalmers.oopp.group16.budget_app.service.Services;
import se.chalmers.oopp.group16.budget_app.utils.ViewLoader;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;
import se.chalmers.oopp.group16.budget_app.utils.observers.Subscription;

public class SavingsPage extends GridPane {

  @FXML private TextField goalNameField;

  @FXML private TextField targetAmountField;

  @FXML private ListView<SavingsGoal> goalsListView;

  private final ILogger logger;
  private final Model model;
  private final Services services;

  private Subscription savingsSubscription;

  public SavingsPage(ILogger logger, Model model, Services services) {
    this.logger = logger;
    this.model = model;
    this.services = services;

    ViewLoader.loadComponent(this, getClass().getResource("SavingsPage.fxml"));
  }

  @FXML
  private void initialize() {
    goalsListView.setCellFactory(
        listView ->
            new ListCell<>() {
              @Override
              protected void updateItem(SavingsGoal goal, boolean empty) {
                super.updateItem(goal, empty);

                if (empty || goal == null) {
                  setText(null);
                } else {
                  setText(
                      goal.getName()
                          + "\nSaved: "
                          + goal.getSavedAmount()
                          + " kr"
                          + " av "
                          + goal.getTargetAmount()
                          + " kr"
                          + "\n"
                          + String.format("%.1f", goal.getProgressPercentage())
                          + "% Achieved"
                          + " | "
                          + goal.getRemainingAmount()
                          + " kr left");
                }
              }
            });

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

  @FXML
  private void handleAddGoal() {
    String name = goalNameField.getText().trim();
    String amountText = targetAmountField.getText().trim();

    if (name.isEmpty() || amountText.isEmpty()) {
      showError("Enter both name and savings goal.");
      return;
    }

    try {
      int targetAmount = Integer.parseInt(amountText);

      if (targetAmount <= 0) {
        showError("Savings goal must be bigger than 0.");
        return;
      }

      SavingsGoal goal = new SavingsGoal(name, targetAmount, 0);
      services.savings().addSavingsGoal(goal);

      goalNameField.clear();
      targetAmountField.clear();

    } catch (NumberFormatException e) {
      showError("Savings goal must be an integer.");
    }
  }

  private void subscribeAndRefresh() {
    var savings = model.savings();
    savingsSubscription =
        savings.onSavingsGoalsChange(goals -> goalsListView.getItems().setAll(goals));
    goalsListView.getItems().setAll(savings.getSavingsGoals());
  }

  private void dispose() {
    if (savingsSubscription != null) {
      savingsSubscription.unsubscribe();
      savingsSubscription = null;
    }
  }

  private void showError(String message) {
    Alert alert = new Alert(Alert.AlertType.ERROR);
    alert.setTitle("incorrect input");
    alert.setHeaderText(null);
    alert.setContentText(message);
    alert.showAndWait();
  }
}
