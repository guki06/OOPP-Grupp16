package se.chalmers.oopp.group16.budget_app.view.components;

import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import se.chalmers.oopp.group16.budget_app.model.savings.SavingsGoal;
import se.chalmers.oopp.group16.budget_app.view.utils.MoneyFormatter;
import se.chalmers.oopp.group16.budget_app.view.utils.ViewLoader;

/**
 * One row in the savings goals table. The bar's length is the goal's size compared with the other
 * goals and its fill is the goal's progress. Actions are handed to the callbacks, so the row does
 * not know about services.
 */
public class SavingsGoalRow extends HBox {
  private final Consumer<String> onDeposit;
  private final Runnable onRemove;

  @FXML private Label nameLabel;
  @FXML private HBox barArea;
  @FXML private ProgressBar progressBar;
  @FXML private Label savedLabel;
  @FXML private Label targetLabel;
  @FXML private HBox depositBox;
  @FXML private TextField depositField;
  @FXML private Label reachedLabel;
  @FXML private Button removeButton;

  /**
   * @param targetShare the goal's target as a share of the largest target, from 0 to 1
   * @param onDeposit receives the text the user typed as the deposit amount
   */
  public SavingsGoalRow(
      SavingsGoal goal, double targetShare, Consumer<String> onDeposit, Runnable onRemove) {
    this.onDeposit = onDeposit;
    this.onRemove = onRemove;
    ViewLoader.loadComponent(this, getClass().getResource("SavingsGoalRow.fxml"));

    nameLabel.setText(goal.name());
    nameLabel.setTooltip(new Tooltip(goal.name()));
    progressBar.setProgress(goal.getProgressPercentage() / 100);
    progressBar.prefWidthProperty().bind(barArea.widthProperty().multiply(targetShare));
    savedLabel.setText(MoneyFormatter.format(goal.savedAmount()));
    targetLabel.setText(" / " + MoneyFormatter.format(goal.targetAmount()) + " kr");

    show(depositBox, !goal.isReached());
    show(reachedLabel, goal.isReached());
    depositField.setAccessibleText("Deposit to " + goal.name());
    removeButton.setAccessibleText("Remove " + goal.name());
  }

  @FXML
  private void handleDeposit() {
    onDeposit.accept(depositField.getText());
  }

  @FXML
  private void handleRemove() {
    onRemove.run();
  }

  private static void show(Node node, boolean visible) {
    node.setVisible(visible);
    node.setManaged(visible);
  }
}
