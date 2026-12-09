package se.chalmers.oopp.group16.budget_app.view.components;

import java.sql.SQLException;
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
import se.chalmers.oopp.group16.budget_app.repository.CategoryRepository.CategoryEntry;
import se.chalmers.oopp.group16.budget_app.transactions.TransactionsModel.Transaction;
import se.chalmers.oopp.group16.budget_app.transactions.TransactionsService;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;

public class NewTransactionDialog extends Dialog<Transaction> {
  private Transaction saved;

  private record CategoryOption(Long id, String label) {
    @Override
    public String toString() {
      return label;
    }
  }

  public NewTransactionDialog(
      Window owner, TransactionsService service, List<CategoryEntry> categories, ILogger logger) {
    initOwner(owner);
    setTitle("New transaction");

    var type = new ChoiceBox<String>();
    type.getItems().setAll("Expense", "Income");
    type.setValue("Expense");
    var amount = new TextField();
    var date = new DatePicker(LocalDate.now());
    date.setEditable(false);
    var category = new ChoiceBox<CategoryOption>();
    category.getItems().add(new CategoryOption(null, "Uncategorized"));
    for (CategoryEntry entry : categories) {
      category.getItems().add(new CategoryOption(entry.id(), entry.category().name()));
    }
    category.getSelectionModel().selectFirst();
    var notes = new TextField();
    var account = new TextField();
    var error = new Label();
    error.setWrapText(true);
    error.setStyle("-fx-text-fill: #b00020;");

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
                    service.createTransaction(
                        date.getValue(),
                        account.getText(),
                        notes.getText(),
                        category.getValue().id(),
                        amount.getText(),
                        "Expense".equals(type.getValue()));
              } catch (IllegalArgumentException ex) {
                error.setText(ex.getMessage());
                event.consume();
              } catch (SQLException ex) {
                logger.error("Could not save transaction: " + ex.getMessage());
                error.setText("Could not save the transaction.");
                event.consume();
              }
            });
  }
}
