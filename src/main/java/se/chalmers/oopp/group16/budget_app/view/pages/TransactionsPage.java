package se.chalmers.oopp.group16.budget_app.view.pages;

import java.util.function.Function;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.AnchorPane;
import se.chalmers.oopp.group16.budget_app.Model;
import se.chalmers.oopp.group16.budget_app.Services;
import se.chalmers.oopp.group16.budget_app.utils.ViewLoader;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;
import se.chalmers.oopp.group16.budget_app.view.components.ActionsCell;

public class TransactionsPage extends AnchorPane {
  ILogger logger;
  Model model;
  Services services;

  @FXML ComboBox<String> dateRangeSelect;
  @FXML TableView<Transaction> transactionsTable;
  @FXML TableColumn<Transaction, String> dateColumn;
  @FXML TableColumn<Transaction, String> accountColumn;
  @FXML TableColumn<Transaction, String> notesColumn;
  @FXML TableColumn<Transaction, String> categoryColumn;
  @FXML TableColumn<Transaction, String> amountColumn;
  @FXML TableColumn<Transaction, Void> actionsColumn;

  public TransactionsPage(ILogger logger, Model model, Services services) {
    this.logger = logger;
    this.model = model;
    this.services = services;
    ViewLoader.loadComponent(this, getClass().getResource("TransactionsPage.fxml"));
  }

  @FXML
  private void initialize() {
    dateRangeSelect
        .getItems()
        .setAll("Today", "Yesterday", "Last 7 days", "Last 30 days", "This month");
    dateRangeSelect.getSelectionModel().selectFirst();

    setTextColumn(dateColumn, Transaction::date);
    setTextColumn(accountColumn, Transaction::account);
    setTextColumn(notesColumn, Transaction::notes);
    setTextColumn(categoryColumn, Transaction::category);
    setTextColumn(amountColumn, Transaction::amount);
    actionsColumn.setSortable(false);
    actionsColumn.setCellFactory(
        column ->
            new ActionsCell<>(
                transaction -> logger.info("Edit transaction: " + transaction),
                transaction -> logger.info("Delete transaction: " + transaction)));
    transactionsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    transactionsTable
        .getItems()
        .setAll(
            new Transaction("1 Dec 26", "Maestro", "Lorem ipsum", "Resor", "3 200"),
            new Transaction("1 Dec 26", "Maestro", "Lorem ipsum", "Mat", "-146"));
  }

  private void setTextColumn(
      TableColumn<Transaction, String> column, Function<Transaction, String> value) {
    column.setCellValueFactory(cell -> new ReadOnlyStringWrapper(value.apply(cell.getValue())));
  }

  private record Transaction(
      String date, String account, String notes, String category, String amount) {}
}
