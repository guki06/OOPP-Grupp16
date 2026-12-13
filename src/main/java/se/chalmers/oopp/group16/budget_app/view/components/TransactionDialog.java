package se.chalmers.oopp.group16.budget_app.view.components;

import java.time.LocalDate;
import java.util.List;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Window;
import se.chalmers.oopp.group16.budget_app.model.transactions.Transaction;
import se.chalmers.oopp.group16.budget_app.repository.CategoryRepository.CategoryEntry;
import se.chalmers.oopp.group16.budget_app.repository.PersistenceException;
import se.chalmers.oopp.group16.budget_app.service.TransactionsService.TransactionInput;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;

public class TransactionDialog extends Dialog<Transaction> {
  private Transaction saved;

  @FunctionalInterface
  public interface SaveAction {
    Transaction save(TransactionInput input) throws PersistenceException;
  }

  private record CategoryOption(Long id, String label) {
    @Override
    public String toString() {
      return label;
    }
  }

  public TransactionDialog(
      Window owner,
      Transaction original,
      List<CategoryEntry> categories,
      SaveAction save,
      ILogger logger) {
    initOwner(owner);
    if (owner != null && owner.getScene() != null) {
      getDialogPane().getStylesheets().addAll(owner.getScene().getStylesheets());
    }
    setTitle(original == null ? "New transaction" : "Edit transaction");

    var type = new ChoiceBox<String>();
    type.getItems().setAll("Expense", "Income");
    type.setValue("Expense");
    var amount = new TextField();
    var date = new DatePicker(LocalDate.now());
    date.setEditable(false);
    var category = new ChoiceBox<CategoryOption>();
    category.getItems().add(new CategoryOption(null, "Uncategorized"));
    category.getSelectionModel().selectFirst();
    for (CategoryEntry entry : categories) {
      var option = new CategoryOption(entry.id(), entry.category().name());
      category.getItems().add(option);
      if (original != null && entry.category().equals(original.category())) {
        category.setValue(option);
      }
    }
    var notes = new TextField();
    var account = new TextField();
    if (original != null) {
      type.setValue(original.isExpense() ? "Expense" : "Income");
      amount.setText(original.amount().magnitudeInKronor().toPlainString().replace('.', ','));
      date.setValue(original.date());
      notes.setText(original.notes());
      account.setText(original.account() == null ? "" : original.account());
    }

    var error = new Label();
    error.setWrapText(true);
    error.getStyleClass().add("error-text");

    var fields = new GridPane();
    fields.setPadding(new Insets(16));
    fields.setHgap(12);
    fields.setVgap(8);
    fields.addRow(0, new Label("Type"), type);
    fields.addRow(1, new Label("Amount (kr)"), amount);
    fields.addRow(2, new Label("Date"), date);
    fields.addRow(3, new Label("Category"), category);
    fields.addRow(4, new Label("Notes"), notes);
    fields.addRow(5, new Label("Account"), account);
    fields.add(error, 0, 6, 2, 1);
    getDialogPane().setContent(fields);

    var saveButton = new ButtonType("Save", ButtonData.OK_DONE);
    getDialogPane().getButtonTypes().setAll(saveButton, ButtonType.CANCEL);
    setResultConverter(button -> button == saveButton ? saved : null);
    getDialogPane()
        .lookupButton(saveButton)
        .addEventFilter(
            ActionEvent.ACTION,
            event -> {
              try {
                saved =
                    save.save(
                        new TransactionInput(
                            date.getValue(),
                            account.getText(),
                            notes.getText(),
                            category.getValue().id(),
                            amount.getText(),
                            "Expense".equals(type.getValue())));
              } catch (IllegalArgumentException ex) {
                error.setText(ex.getMessage());
                event.consume();
              } catch (PersistenceException ex) {
                logger.error("Could not save transaction: " + ex.getMessage());
                error.setText("Could not save the transaction.");
                event.consume();
              }
            });
  }
}
