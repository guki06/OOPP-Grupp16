package se.chalmers.oopp.group16.budget_app.view.components;

import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.scene.control.TableCell;
import javafx.scene.layout.HBox;
import se.chalmers.oopp.group16.budget_app.view.utils.ViewLoader;

public class ActionsCell<T> extends TableCell<T, Void> {
  private final Consumer<T> onEdit;
  private final Consumer<T> onDelete;

  @FXML HBox buttons;

  public ActionsCell(Consumer<T> onEdit, Consumer<T> onDelete) {
    this.onEdit = onEdit;
    this.onDelete = onDelete;
    ViewLoader.loadComponent(this, getClass().getResource("ActionsCell.fxml"));
    setGraphic(null);
  }

  @FXML
  private void handleEdit() {
    handleAction(onEdit);
  }

  @FXML
  private void handleDelete() {
    handleAction(onDelete);
  }

  private void handleAction(Consumer<T> action) {
    if (getTableRow() != null) {
      T item = getTableRow().getItem();
      if (item != null) {
        action.accept(item);
      }
    }
  }

  @Override
  protected void updateItem(Void item, boolean empty) {
    super.updateItem(item, empty);
    setText(null);
    setGraphic(empty ? null : buttons);
  }
}
