package se.chalmers.oopp.group16.budget_app.view.pages;

import java.time.LocalDate;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.AnchorPane;
import se.chalmers.oopp.group16.budget_app.Model;
import se.chalmers.oopp.group16.budget_app.Services;
import se.chalmers.oopp.group16.budget_app.transactions.TransactionsModel.Transaction;
import se.chalmers.oopp.group16.budget_app.utils.DateFormatter;
import se.chalmers.oopp.group16.budget_app.utils.ViewLoader;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;
import se.chalmers.oopp.group16.budget_app.utils.observers.Subscription;
import se.chalmers.oopp.group16.budget_app.view.components.ActionsCell;

public class TransactionsPage extends AnchorPane {
  ILogger logger;
  Model model;
  Services services;

  @FXML ComboBox<String> dateRangeSelect;
  @FXML TableView<Transaction> transactionsTable;
  @FXML TableColumn<Transaction, LocalDate> dateColumn;
  @FXML TableColumn<Transaction, String> accountColumn;
  @FXML TableColumn<Transaction, String> notesColumn;
  @FXML TableColumn<Transaction, String> categoryColumn;
  @FXML TableColumn<Transaction, String> amountColumn;
  @FXML TableColumn<Transaction, Void> actionsColumn;

  Subscription transactionsSub;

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

    dateColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().date()));
    dateColumn.setCellFactory(
        column ->
            new TableCell<>() {
              @Override
              protected void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setText(empty || date == null ? null : DateFormatter.format(date));
              }
            });
    setTextColumn(accountColumn, Transaction::account);
    setTextColumn(notesColumn, Transaction::notes);
    setTextColumn(categoryColumn, Transaction::category);
    setTextColumn(amountColumn, Transaction::formattedAmount);
    actionsColumn.setSortable(false);
    actionsColumn.setCellFactory(
        column ->
            new ActionsCell<>(
                services.transactions()::editTransaction,
                services.transactions()::deleteTransaction));
    transactionsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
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
    var transactions = model.transactions();
    transactionsSub =
        transactions.onTransactionsChange(items -> transactionsTable.getItems().setAll(items));
    transactionsTable.getItems().setAll(transactions.getTransactions());
  }

  private void dispose() {
    if (transactionsSub != null) {
      transactionsSub.unsubscribe();
      transactionsSub = null;
    }
  }

  private void setTextColumn(
      TableColumn<Transaction, String> column, Function<Transaction, String> value) {
    column.setCellValueFactory(cell -> new ReadOnlyStringWrapper(value.apply(cell.getValue())));
  }
}
