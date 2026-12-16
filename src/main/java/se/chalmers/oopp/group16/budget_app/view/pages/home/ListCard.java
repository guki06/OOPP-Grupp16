package se.chalmers.oopp.group16.budget_app.view.pages.home;

import java.util.List;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.VBox;
import se.chalmers.oopp.group16.budget_app.view.utils.ViewLoader;

/**
 * A card on the home page with a title, an optional "View all" link, an optional header node under
 * the title and a list of rows, separated by lines.
 */
public class ListCard extends VBox {
  private static final String PLACEHOLDER = "Nothing to show yet.";

  @FXML private Label titleLabel;
  @FXML private VBox rows;
  @FXML private Hyperlink viewAllLink;

  private Node header;

  public ListCard() {
    ViewLoader.loadComponent(this, getClass().getResource("ListCard.fxml"));
  }

  public String getTitle() {
    return titleLabel.getText();
  }

  public void setTitle(String title) {
    titleLabel.setText(title);
  }

  public Node getHeader() {
    return header;
  }

  /** Shows {@code node} between the title and the rows; {@code null} shows nothing there. */
  public void setHeader(Node node) {
    getChildren().remove(header);
    header = node;
    if (node != null) {
      getChildren().add(getChildren().indexOf(rows), node);
    }
  }

  public EventHandler<ActionEvent> getOnViewAll() {
    return viewAllLink.getOnAction();
  }

  /** Shows a "View all" link in the header that runs {@code handler}; {@code null} hides it. */
  public void setOnViewAll(EventHandler<ActionEvent> handler) {
    viewAllLink.setOnAction(handler);
    viewAllLink.setVisible(handler != null);
    viewAllLink.setManaged(handler != null);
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
