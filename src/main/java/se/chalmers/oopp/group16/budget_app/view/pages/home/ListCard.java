package se.chalmers.oopp.group16.budget_app.view.pages.home;

import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.VBox;
import se.chalmers.oopp.group16.budget_app.utils.ViewLoader;

/** A card on the home page with a title and a list of rows, separated by lines. */
public class ListCard extends VBox {
  private static final String PLACEHOLDER = "Nothing to show yet.";

  @FXML private Label titleLabel;
  @FXML private VBox rows;

  public ListCard() {
    ViewLoader.loadComponent(this, getClass().getResource("ListCard.fxml"));
  }

  public String getTitle() {
    return titleLabel.getText();
  }

  public void setTitle(String title) {
    titleLabel.setText(title);
  }

  /** Replaces the rows of the card, or shows a placeholder when {@code newRows} is empty. */
  public void setRows(List<? extends Node> newRows) {
    rows.getChildren().clear();
    if (newRows.isEmpty()) {
      var placeholder = new Label(PLACEHOLDER);
      placeholder.getStyleClass().add("muted");
      rows.getChildren().add(placeholder);
      return;
    }
    for (Node row : newRows) {
      if (!rows.getChildren().isEmpty()) {
        rows.getChildren().add(new Separator());
      }
      rows.getChildren().add(row);
    }
  }
}
