package se.chalmers.oopp.group16.budget_app.view.pages;

import java.util.Comparator;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import se.chalmers.oopp.group16.budget_app.model.savings.SavingsGoal;
import se.chalmers.oopp.group16.budget_app.model.savings.SavingsPlan;
import se.chalmers.oopp.group16.budget_app.repository.PersistenceException;
import se.chalmers.oopp.group16.budget_app.service.Services;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;
import se.chalmers.oopp.group16.budget_app.utils.observers.Subscription;
import se.chalmers.oopp.group16.budget_app.view.components.NewGoalDialog;
import se.chalmers.oopp.group16.budget_app.view.components.SavingsGoalRow;
import se.chalmers.oopp.group16.budget_app.view.utils.ViewLoader;

/**
 * Controller for the savings page: a table of goals, largest target first. Validation, progress and
 * how the goals compare in size come from {@link SavingsPlan} and {@link SavingsGoal}.
 */
public class SavingsPage extends VBox {
  private static final Comparator<SavingsGoal> LARGEST_TARGET_FIRST =
      Comparator.comparing(SavingsGoal::targetAmount, Comparator.reverseOrder());

  @FXML private Label message;
  @FXML private VBox goalsList;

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
    message.managedProperty().bind(message.textProperty().isNotEmpty());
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
  private void handleNewGoal() {
    if (plan == null) {
      return;
    }
    message.setText("");
    new NewGoalDialog(
            getScene().getWindow(),
            (name, targetText) -> services.savings().createGoal(plan, name, targetText))
        .showAndWait();
  }

  private void subscribeAndRefresh() {
    try {
      plan = services.savings().loadPlan();
    } catch (PersistenceException ex) {
      logger.error("Could not load savings goals: " + ex.getMessage());
      message.setText("Could not load your savings goals. Please try again.");
      return;
    }
    savingsSubscription = plan.onChange(goals -> refreshGoals());
    refreshGoals();
  }

  private void dispose() {
    if (savingsSubscription != null) {
      savingsSubscription.unsubscribe();
      savingsSubscription = null;
    }
  }

  private void refreshGoals() {
    List<SavingsGoal> goals = plan.getGoals(LARGEST_TARGET_FIRST);
    if (goals.isEmpty()) {
      var empty = new Label("You have no savings goals yet.");
      empty.getStyleClass().add("savings-empty");
      goalsList.getChildren().setAll(empty);
      return;
    }
    goalsList.getChildren().setAll(goals.stream().map(this::createRow).toList());
  }

  private Node createRow(SavingsGoal goal) {
    return new SavingsGoalRow(
        goal,
        plan.getTargetShare(goal),
        amountText -> deposit(goal, amountText),
        () -> removeGoal(goal));
  }

  private void deposit(SavingsGoal goal, String amountText) {
    try {
      SavingsGoal updated = services.savings().deposit(plan, goal, amountText);
      message.setText(updated.isReached() ? updated.name() + " is reached!" : "");
    } catch (IllegalArgumentException ex) {
      message.setText(ex.getMessage());
    } catch (PersistenceException ex) {
      message.setText("Could not save the deposit. Please try again.");
    }
  }

  private void removeGoal(SavingsGoal goal) {
    try {
      services.savings().removeGoal(plan, goal);
      message.setText("");
    } catch (PersistenceException ex) {
      message.setText("Could not remove the goal. Please try again.");
    }
  }
}
