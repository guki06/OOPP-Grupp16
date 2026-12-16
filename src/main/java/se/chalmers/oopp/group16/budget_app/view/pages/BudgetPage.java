package se.chalmers.oopp.group16.budget_app.view.pages;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.fxml.FXML;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.Category;
import se.chalmers.oopp.group16.budget_app.model.CategoryCatalog;
import se.chalmers.oopp.group16.budget_app.model.budget.Budget;
import se.chalmers.oopp.group16.budget_app.model.budget.BudgetLimit;
import se.chalmers.oopp.group16.budget_app.model.budget.CategoryBudget;
import se.chalmers.oopp.group16.budget_app.repository.PersistenceException;
import se.chalmers.oopp.group16.budget_app.service.Services;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;
import se.chalmers.oopp.group16.budget_app.utils.observers.Subscription;
import se.chalmers.oopp.group16.budget_app.view.components.Icon;
import se.chalmers.oopp.group16.budget_app.view.utils.MoneyFormatter;
import se.chalmers.oopp.group16.budget_app.view.utils.ViewLoader;

/**
 * Controller for the budget page: every category with this month's spending, where a limit is set
 * or changed right in its row. The rows and their order come from {@link Budget#overview}.
 */
public class BudgetPage extends AnchorPane {
  private final ILogger logger;
  private final Services services;
  private Budget budget;
  private CategoryCatalog categories;

  /** The category whose limit is being edited, or {@code null}. */
  private Category editing;

  /** The text typed into the limit field, kept when the rows are rebuilt. */
  private String draft = "";

  /** Why the last save failed, or {@code null}. */
  private String editError;

  /**
   * The category whose limit was just saved or removed, highlighted so the user sees where it
   * moved.
   */
  private Category lastChanged;

  private static final Color SAVED_HIGHLIGHT = Color.web("#fff6e0");
  private Timeline savedFade;

  @FXML private Label message;
  @FXML private VBox header;
  @FXML private VBox rows;
  private Subscription budgetSubscription;

  public BudgetPage(ILogger logger, Services services) {
    this.logger = logger;
    this.services = services;
    ViewLoader.loadComponent(this, getClass().getResource("BudgetPage.fxml"));
  }

  @FXML
  private void initialize() {
    message.managedProperty().bind(message.textProperty().isNotEmpty());
    message.visibleProperty().bind(message.textProperty().isNotEmpty());
    header
        .getChildren()
        .add(
            styled(
                cells(
                    new Label("Category"),
                    new Label("Spent this month"),
                    new Label("Monthly limit"),
                    new Label("Status")),
                "budget-header"));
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
    try {
      budget = services.budget().loadBudget();
      categories = services.categories().loadCatalog();
    } catch (PersistenceException ex) {
      logger.error("Could not load the budget: " + ex.getMessage());
      message.setText("Could not load the budget. Please try again.");
      return;
    }
    budgetSubscription = budget.onChange(this::refreshRows);
    refreshRows();
  }

  private void dispose() {
    if (budgetSubscription != null) {
      budgetSubscription.unsubscribe();
      budgetSubscription = null;
    }
  }

  private void refreshRows() {
    if (savedFade != null) {
      savedFade.stop();
    }
    rows.getChildren().clear();
    var overview = budget.overview(categories.getCategories());
    if (overview.isEmpty()) {
      var empty =
          new Label(
              "You have no categories yet. Give a transaction a category, then set a limit for it"
                  + " here.");
      empty.setWrapText(true);
      rows.getChildren().add(styled(new HBox(empty), "budget-row"));
      return;
    }
    for (CategoryBudget item : overview) {
      rows.getChildren().add(createRow(item));
    }
  }

  private Node createRow(CategoryBudget item) {
    boolean isEditing = item.category().equals(editing);
    var name = styled(new Label(item.category().name()), "budget-name");
    var spent = new Label(kronor(item.spent()));
    var row =
        isEditing
            ? cells(name, spent, createEditor(item), createSuggestion(item))
            : cells(name, spent, createLimitCell(item), createStatus(item));
    styled(row, "budget-row");
    if (isEditing) {
      row.getStyleClass().add("editing");
    } else if (item.category().equals(lastChanged)) {
      fadeOutHighlight(row);
    }
    return row;
  }

  /** Highlights the row that was just changed, then fades back to the normal background. */
  private void fadeOutHighlight(Region row) {
    var strength = new SimpleDoubleProperty(1);
    row.setBackground(highlight(1));
    strength.addListener((property, oldValue, newValue) -> row.setBackground(highlight(newValue)));
    savedFade =
        new Timeline(
            new KeyFrame(Duration.seconds(1)),
            new KeyFrame(Duration.seconds(2.5), new KeyValue(strength, 0)));
    savedFade.setOnFinished(
        event -> {
          lastChanged = null;
          row.setBackground(null);
        });
    savedFade.play();
  }

  private static Background highlight(Number strength) {
    Color color = SAVED_HIGHLIGHT.deriveColor(0, 1, 1, strength.doubleValue());
    return new Background(new BackgroundFill(color, CornerRadii.EMPTY, Insets.EMPTY));
  }

  private static Button iconButton(Node icon, String description) {
    var button = styled(new Button(), "budget-icon-button");
    button.setGraphic(icon);
    button.setAccessibleText(description);
    button.setTooltip(new Tooltip(description));
    return button;
  }

  private Node createLimitCell(CategoryBudget item) {
    String name = item.category().name();
    if (item.limit().isEmpty()) {
      var setButton = styled(new Button("+ Set limit"), "budget-set-button");
      setButton.setAccessibleText("Set a limit for " + name);
      setButton.setOnAction(event -> startEditing(item.category(), ""));
      return setButton;
    }
    BudgetLimit limit = item.limit().get();
    var amount = styled(new Label(kronor(limit.limit())), "budget-limit");
    var changeButton = iconButton(Icon.edit(), "Change the limit for " + name);
    changeButton.setOnAction(
        event -> startEditing(item.category(), limit.limit().magnitudeInKronor().toPlainString()));
    var removeButton = iconButton(Icon.delete(), "Remove the limit for " + name);
    removeButton.getStyleClass().add("danger");
    removeButton.setOnAction(event -> removeLimit(item.category()));
    var cell = new HBox(2, amount, changeButton, removeButton);
    cell.setAlignment(Pos.CENTER_LEFT);
    return cell;
  }

  private Node createStatus(CategoryBudget item) {
    if (item.limit().isEmpty()) {
      return styled(new Label("No limit"), "muted");
    }
    Amount remaining = item.remaining().orElseThrow();
    String text = kronor(remaining) + " left";
    String tone = "on-track";
    if (item.status() == CategoryBudget.Status.REACHED) {
      text = remaining.isZero() ? "Limit reached" : kronor(remaining.abs()) + " over the limit";
      tone = "reached";
    } else if (item.status() == CategoryBudget.Status.NEARLY_REACHED) {
      text += " · almost reached";
      tone = "nearly";
    }
    var bar = styled(new ProgressBar(Math.min(1, item.percentUsed() / 100)), "share-bar");
    bar.getStyleClass().add("budget-bar");
    bar.setMaxWidth(Double.MAX_VALUE);
    bar.getStyleClass().add(tone);
    var status = styled(new Label(text), "budget-status");
    status.getStyleClass().add(tone);
    return new VBox(6, bar, status);
  }

  private Node createEditor(CategoryBudget item) {
    var field = new TextField(draft);
    field.setPromptText("Amount");
    field.setPrefColumnCount(6);
    field.setAccessibleText("Monthly limit for " + item.category().name() + " in kronor");
    field.textProperty().addListener((property, oldText, newText) -> draft = newText);
    field.setOnAction(event -> saveLimit());
    field.setOnKeyPressed(
        event -> {
          if (event.getCode() == KeyCode.ESCAPE) {
            stopEditing();
          }
        });
    if (editError != null) {
      field.getStyleClass().add("input-error");
    }
    Platform.runLater(field::requestFocus);

    var saveButton = styled(new Button("Save"), "primary");
    saveButton.setOnAction(event -> saveLimit());
    var cancelButton = styled(new Button("Cancel"), "budget-link");
    cancelButton.setOnAction(event -> stopEditing());
    var editor = new HBox(6, field, new Label("kr"), saveButton, cancelButton);
    editor.setAlignment(Pos.CENTER_LEFT);
    return editor;
  }

  private Node createSuggestion(CategoryBudget item) {
    var cell = new VBox(2);
    if (item.spentLastMonth().isZero()) {
      cell.getChildren().add(styled(new Label("Nothing spent here last month."), "muted"));
    } else {
      String lastMonth = item.spentLastMonth().magnitudeInKronor().toPlainString();
      var useLastMonth = new Hyperlink("Use " + kronor(item.spentLastMonth()));
      useLastMonth.setOnAction(event -> startEditing(item.category(), lastMonth));
      cell.getChildren()
          .addAll(
              styled(
                  new Label("Last month you spent " + kronor(item.spentLastMonth()) + "."),
                  "muted"),
              useLastMonth);
    }
    if (editError != null) {
      var error = styled(new Label(editError), "error-text");
      error.setWrapText(true);
      cell.getChildren().add(error);
    }
    return cell;
  }

  private void startEditing(Category category, String text) {
    editing = category;
    draft = text;
    editError = null;
    lastChanged = null;
    message.setText("");
    refreshRows();
  }

  private void stopEditing() {
    editing = null;
    editError = null;
    refreshRows();
  }

  /**
   * Saves the typed limit. The page state is set for success first, because the budget's change
   * event rebuilds the rows; a failure puts the editor back.
   */
  private void saveLimit() {
    Category category = editing;
    editing = null;
    editError = null;
    lastChanged = category;
    try {
      services.budget().setLimit(budget, category, draft);
    } catch (IllegalArgumentException ex) {
      reopenEditor(category, ex.getMessage());
    } catch (PersistenceException ex) {
      reopenEditor(category, "Could not save the limit. Please try again.");
    }
  }

  private void reopenEditor(Category category, String error) {
    editing = category;
    editError = error;
    lastChanged = null;
    refreshRows();
  }

  /** Removes the limit. As in {@link #saveLimit}, the change event rebuilds the rows. */
  private void removeLimit(Category category) {
    lastChanged = category;
    message.setText("");
    try {
      services.budget().removeLimit(budget, category);
    } catch (PersistenceException ex) {
      lastChanged = null;
      message.setText("Could not remove the limit. Please try again.");
    }
  }

  /** Lays out the four columns of the table, so every row lines up with the header. */
  private static GridPane cells(Node name, Node spent, Node limit, Node status) {
    var grid = new GridPane();
    grid.setHgap(16);
    var spentColumn = fixedColumn(130);
    spentColumn.setHalignment(HPos.RIGHT);
    var statusColumn = new ColumnConstraints();
    statusColumn.setHgrow(Priority.ALWAYS);
    statusColumn.setMinWidth(180);
    grid.getColumnConstraints()
        .addAll(fixedColumn(170), spentColumn, fixedColumn(270), statusColumn);
    grid.addRow(0, name, spent, limit, status);
    return grid;
  }

  private static ColumnConstraints fixedColumn(double width) {
    var column = new ColumnConstraints(width);
    column.setMinWidth(width);
    return column;
  }

  private static <T extends Node> T styled(T node, String styleClass) {
    node.getStyleClass().add(styleClass);
    return node;
  }

  private static String kronor(Amount amount) {
    return MoneyFormatter.format(amount) + " kr";
  }
}
