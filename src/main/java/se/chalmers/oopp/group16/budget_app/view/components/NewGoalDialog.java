package se.chalmers.oopp.group16.budget_app.view.components;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Window;
import se.chalmers.oopp.group16.budget_app.model.savings.SavingsGoal;
import se.chalmers.oopp.group16.budget_app.repository.PersistenceException;
import se.chalmers.oopp.group16.budget_app.view.utils.ViewLoader;

/**
 * Asks for a new savings goal's name and target. Creating the goal is handed to a callback, so the
 * dialog does not know about services. It stays open and shows the error when the callback rejects
 * the input or cannot save it.
 */
public class NewGoalDialog extends Dialog<SavingsGoal> {

  /** Creates the goal from the user's input, or throws with a message for the user. */
  @FunctionalInterface
  public interface CreateAction {
    SavingsGoal create(String name, String targetText)
        throws IllegalArgumentException, PersistenceException;
  }

  private final CreateAction createAction;
  private SavingsGoal created;

  @FXML private TextField nameField;
  @FXML private TextField targetField;
  @FXML private Label errorLabel;

  public NewGoalDialog(Window owner, CreateAction createAction) {
    this.createAction = createAction;
    ViewLoader.loadComponent(getDialogPane(), this, getClass().getResource("NewGoalDialog.fxml"));
    initOwner(owner);
    if (owner != null && owner.getScene() != null) {
      getDialogPane().getStylesheets().addAll(owner.getScene().getStylesheets());
    }
    setTitle("New savings goal");

    var createButton = new ButtonType("Create goal", ButtonData.OK_DONE);
    getDialogPane().getButtonTypes().setAll(createButton, ButtonType.CANCEL);
    var create = getDialogPane().lookupButton(createButton);
    create.getStyleClass().add("primary");
    create.addEventFilter(ActionEvent.ACTION, this::handleCreate);
    setResultConverter(button -> button == createButton ? created : null);
    setOnShown(event -> nameField.requestFocus());
  }

  private void handleCreate(ActionEvent event) {
    try {
      created = createAction.create(nameField.getText(), targetField.getText());
    } catch (IllegalArgumentException ex) {
      errorLabel.setText(ex.getMessage());
      event.consume();
    } catch (PersistenceException ex) {
      errorLabel.setText("Could not save the goal. Please try again.");
      event.consume();
    }
  }
}
