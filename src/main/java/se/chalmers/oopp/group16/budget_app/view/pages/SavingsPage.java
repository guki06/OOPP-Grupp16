package se.chalmers.oopp.group16.budget_app.view.pages;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import se.chalmers.oopp.group16.budget_app.model.savings.SavingsGoal;
import se.chalmers.oopp.group16.budget_app.model.savings.SavingsPlan;
import se.chalmers.oopp.group16.budget_app.repository.PersistenceException;
import se.chalmers.oopp.group16.budget_app.service.Services;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;
import se.chalmers.oopp.group16.budget_app.utils.observers.Subscription;
import se.chalmers.oopp.group16.budget_app.view.utils.MoneyFormatter;
import se.chalmers.oopp.group16.budget_app.view.utils.ViewLoader;

/** Controller for the savings page. Validation and progress live in {@link SavingsGoal}. */
public class SavingsPage extends GridPane {
  @FXML private TextField goalNameField;
  @FXML private TextField targetAmountField;
  @FXML private TextField depositField;
  @FXML private Label message;
  @FXML private ListView<SavingsGoal> goalsListView;

  private final ILogger logger;
  private final Services services;
  private SavingsPlan plan;
  private Subscription savingsSubscription;

  public SavingsPage(ILogger logger, Services services) {
    this.logger = logger;
    this.services = services;
    ViewLoader.loadComponent(this, getClass().getResource("SavingsPage.fxml"));
  }

  @FXML
  private void initialize() {
    goalsListView.setCellFactory(listView -> new GoalCell());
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
    if (plan == null) {
      return;
    }
    try {
      services.savings().createGoal(plan, goalNameField.getText(), targetAmountField.getText());
      goalNameField.clear();
      targetAmountField.clear();
      message.setText("");
    } catch (IllegalArgumentException ex) {
      message.setText(ex.getMessage());
    } catch (PersistenceException ex) {
      message.setText("Could not save the goal. Please try again.");
    }
  }

  @FXML
  private void handleDeposit() {
    SavingsGoal goal = goalsListView.getSelectionModel().getSelectedItem();
    if (goal == null) {
      message.setText("Select a savings goal first.");
      return;
    }
    try {
      SavingsGoal updated = services.savings().deposit(plan, goal, depositField.getText());
      goalsListView.getSelectionModel().select(updated);
      depositField.clear();
      message.setText(updated.isReached() ? updated.name() + " is reached!" : "");
    } catch (IllegalArgumentException ex) {
      message.setText(ex.getMessage());
    } catch (PersistenceException ex) {
      message.setText("Could not save the deposit. Please try again.");
    }
  }

  @FXML
  private void handleRemoveGoal() {
    SavingsGoal goal = goalsListView.getSelectionModel().getSelectedItem();
    if (goal == null) {
      message.setText("Select a savings goal first.");
      return;
    }
    try {
      services.savings().removeGoal(plan, goal);
      message.setText("");
    } catch (PersistenceException ex) {
      message.setText("Could not remove the goal. Please try again.");
    }
  }

  private void subscribeAndRefresh() {
    try {
      plan = services.savings().loadPlan();
    } catch (PersistenceException ex) {
      logger.error("Could not load savings goals: " + ex.getMessage());
      message.setText("Could not load your savings goals. Please try again.");
      return;
    }
    savingsSubscription = plan.onChange(goals -> goalsListView.getItems().setAll(goals));
    goalsListView.getItems().setAll(plan.getGoals());
  }

  private void dispose() {
    if (savingsSubscription != null) {
      savingsSubscription.unsubscribe();
      savingsSubscription = null;
    }
  }

  private static final class GoalCell extends ListCell<SavingsGoal> {
    @Override
    protected void updateItem(SavingsGoal goal, boolean empty) {
      super.updateItem(goal, empty);
      if (empty || goal == null) {
        setText(null);
        return;
      }
      setText(
          goal.name()
              + "\nSaved: "
              + MoneyFormatter.format(goal.savedAmount())
              + " kr of "
              + MoneyFormatter.format(goal.targetAmount())
              + " kr\n"
              + String.format("%.1f", goal.getProgressPercentage())
              + "% achieved | "
              + MoneyFormatter.format(goal.getRemainingAmount())
              + " kr left");
    }
  }
}
