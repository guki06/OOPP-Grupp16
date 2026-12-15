package se.chalmers.oopp.group16.budget_app.view.components;

import java.util.List;
import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import se.chalmers.oopp.group16.budget_app.model.Category;
import se.chalmers.oopp.group16.budget_app.model.CategoryCatalog;
import se.chalmers.oopp.group16.budget_app.repository.PersistenceException;
import se.chalmers.oopp.group16.budget_app.utils.observers.Subscription;

/**
 * Lets the user pick a category from the {@link CategoryCatalog}, or create a new one through "+
 * New category…". Call {@link #connect} before use.
 */
public class CategoryPicker extends HBox {
  private static final String ERROR_CLASS = "input-error";

  /** Creates a category from the typed name. */
  @FunctionalInterface
  public interface CreateAction {
    Category create(String name) throws PersistenceException;
  }

  private record Option(Category category, String label) {
    @Override
    public String toString() {
      return label;
    }
  }

  private static final Option NONE = new Option(null, "No category");
  private static final Option NEW = new Option(null, "+ New category…");

  private final ComboBox<Option> picker = new ComboBox<>();
  private final TextField nameField = new TextField();
  private final Button saveButton = new Button("✓");
  private final Button cancelButton = new Button("✕");

  private CategoryCatalog catalog;
  private CreateAction createAction;
  private Subscription subscription;
  private boolean allowNone;
  private boolean updating;
  private Option previous;

  public CategoryPicker() {
    super(4);
    picker.setPromptText("Category");
    picker.setMaxWidth(Double.MAX_VALUE);
    // Keeps the prompt text visible after the selection is cleared.
    picker.setButtonCell(
        new ListCell<>() {
          @Override
          protected void updateItem(Option item, boolean empty) {
            super.updateItem(item, empty);
            setText(empty || item == null ? picker.getPromptText() : item.label());
          }
        });
    nameField.setPromptText("Enter a new category…");
    HBox.setHgrow(picker, Priority.ALWAYS);
    HBox.setHgrow(nameField, Priority.ALWAYS);

    picker
        .valueProperty()
        .addListener(
            (property, oldValue, newValue) -> {
              if (!updating && newValue == NEW) {
                previous = oldValue;
                showNameField(true);
              }
            });
    nameField.setOnAction(
        event -> {
          event.consume();
          createCategory();
        });
    nameField.setOnKeyPressed(
        event -> {
          if (event.getCode() == KeyCode.ESCAPE) {
            event.consume();
            cancelNewCategory();
          }
        });
    saveButton.setOnAction(event -> createCategory());
    cancelButton.setOnAction(event -> cancelNewCategory());

    sceneProperty()
        .addListener(
            (property, oldScene, newScene) -> {
              if (newScene == null) {
                unsubscribe();
              } else {
                subscribe();
              }
            });

    getChildren().addAll(picker, nameField, saveButton, cancelButton);
    showNameField(false);
  }

  /** Shows the categories in {@code catalog} and creates new ones with {@code createAction}. */
  public void connect(CategoryCatalog catalog, CreateAction createAction) {
    this.catalog = catalog;
    this.createAction = createAction;
    setCategories(catalog.getCategories());
    if (getScene() != null) {
      subscribe();
    }
  }

  /** Whether "No category" can be picked; it is then picked by default. */
  public boolean isAllowNone() {
    return allowNone;
  }

  public void setAllowNone(boolean allowNone) {
    this.allowNone = allowNone;
    if (catalog != null) {
      setCategories(catalog.getCategories());
    }
    clear();
  }

  /** The picked category name, or an empty string when none is picked. */
  public String getCategoryName() {
    Option value = picker.getValue();
    return value == null || value.category() == null ? "" : value.category().name();
  }

  /** Picks {@code category}; {@code null} picks nothing. */
  public void select(Category category) {
    picker.setValue(category == null ? defaultOption() : optionFor(category));
  }

  /** Goes back to the picker with nothing picked. */
  public void clear() {
    nameField.clear();
    showNameField(false);
    picker.setValue(defaultOption());
  }

  private void subscribe() {
    if (catalog != null && subscription == null) {
      subscription = catalog.onChange(this::setCategories);
      setCategories(catalog.getCategories());
    }
  }

  private void unsubscribe() {
    if (subscription != null) {
      subscription.unsubscribe();
      subscription = null;
    }
  }

  private void setCategories(List<Category> categories) {
    Option current = picker.getValue();
    updating = true;
    if (allowNone) {
      picker.getItems().setAll(NONE);
    } else {
      picker.getItems().clear();
    }
    categories.forEach(category -> picker.getItems().add(optionFor(category)));
    picker.getItems().add(NEW);
    picker.setValue(picker.getItems().contains(current) ? current : defaultOption());
    updating = false;
  }

  private void createCategory() {
    try {
      Category created = createAction.create(nameField.getText());
      nameField.getStyleClass().remove(ERROR_CLASS);
      nameField.clear();
      showNameField(false);
      select(created);
    } catch (IllegalArgumentException | PersistenceException ex) {
      if (!nameField.getStyleClass().contains(ERROR_CLASS)) {
        nameField.getStyleClass().add(ERROR_CLASS);
      }
    }
  }

  private void cancelNewCategory() {
    nameField.getStyleClass().remove(ERROR_CLASS);
    nameField.clear();
    showNameField(false);
    picker.setValue(previous == null ? defaultOption() : previous);
  }

  private Option optionFor(Category category) {
    return new Option(category, category.name());
  }

  private Option defaultOption() {
    return allowNone ? NONE : null;
  }

  private void showNameField(boolean show) {
    picker.setVisible(!show);
    picker.setManaged(!show);
    for (var node : List.of(nameField, saveButton, cancelButton)) {
      node.setVisible(show);
      node.setManaged(show);
    }
    if (show) {
      Platform.runLater(nameField::requestFocus);
    }
  }
}
