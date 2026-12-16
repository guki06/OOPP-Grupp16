package se.chalmers.oopp.group16.budget_app.view.pages;

import java.time.LocalDate;
import java.util.Objects;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.AnchorPane;
import se.chalmers.oopp.group16.budget_app.model.CategoryCatalog;
import se.chalmers.oopp.group16.budget_app.model.transactions.DateRange;
import se.chalmers.oopp.group16.budget_app.model.transactions.Transaction;
import se.chalmers.oopp.group16.budget_app.model.transactions.TransactionsPageModel;
import se.chalmers.oopp.group16.budget_app.repository.PersistenceException;
import se.chalmers.oopp.group16.budget_app.service.Services;
import se.chalmers.oopp.group16.budget_app.utils.logger.ILogger;
import se.chalmers.oopp.group16.budget_app.utils.observers.Subscription;
import se.chalmers.oopp.group16.budget_app.view.components.ActionsCell;
import se.chalmers.oopp.group16.budget_app.view.components.TransactionDialog;
import se.chalmers.oopp.group16.budget_app.view.components.TransactionDialog.SaveAction;
import se.chalmers.oopp.group16.budget_app.view.utils.DateFormatter;
import se.chalmers.oopp.group16.budget_app.view.utils.MoneyFormatter;
import se.chalmers.oopp.group16.budget_app.view.utils.ViewLoader;

public class TransactionsPage extends AnchorPane {
  ILogger logger;
  Services services;
  TransactionsPageModel page;

  @FXML ComboBox<DateRange> dateRangeSelect;
  @FXML Label transactionMessage;
  @FXML TableView<Transaction> transactionsTable;
  @FXML TableColumn<Transaction, LocalDate> dateColumn;
  @FXML TableColumn<Transaction, String> accountColumn;
  @FXML TableColumn<Transaction, String> notesColumn;
  @FXML TableColumn<Transaction, String> categoryColumn;
  @FXML TableColumn<Transaction, String> amountColumn;
  @FXML TableColumn<Transaction, Void> actionsColumn;

  Subscription transactionsSub;

  public TransactionsPage(ILogger logger, Services services) {
    this.logger = logger;
    this.services = services;
    ViewLoader.loadComponent(this, getClass().getResource("TransactionsPage.fxml"));
  }

  @FXML
  private void initialize() {
    dateRangeSelect.getItems().setAll(DateRange.values());
    dateRangeSelect.setCellFactory(view -> createDateRangeCell());
    dateRangeSelect.setButtonCell(createDateRangeCell());
    dateRangeSelect.setOnAction(
        event -> {
          DateRange range = dateRangeSelect.getValue();
          if (range != null && page != null) {
            services.transactions().selectDateRange(page, range);
            transactionMessage.setText("");
          }
        });
    transactionMessage.managedProperty().bind(transactionMessage.textProperty().isNotEmpty());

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
    setTextColumn(categoryColumn, transaction -> Objects.toString(transaction.category(), ""));
    setTextColumn(amountColumn, transaction -> MoneyFormatter.format(transaction.amount()));
    actionsColumn.setSortable(false);
    actionsColumn.setCellFactory(
        column -> new ActionsCell<>(this::handleEditTransaction, this::handleDeleteTransaction));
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

  @FXML
  private void handleNewTransaction() {
    if (page == null) {
      return;
    }
    openTransactionDialog(
        null, input -> services.transactions().createTransaction(page.ledger(), input));
  }

  private void handleEditTransaction(Transaction transaction) {
    openTransactionDialog(
        transaction,
        input -> services.transactions().editTransaction(page.ledger(), transaction, input));
  }

  private void handleDeleteTransaction(Transaction transaction) {
    if (!services.transactions().deleteTransaction(page.ledger(), transaction)) {
      transactionMessage.setText("Could not delete the transaction.");
    }
  }

  private void openTransactionDialog(Transaction original, SaveAction save) {
    transactionMessage.setText("");
    try {
      CategoryCatalog categories = services.categories().loadCatalog();
      var dialog =
          new TransactionDialog(
              getScene().getWindow(),
              original,
              categories,
              name -> services.categories().findOrCreate(categories, name),
              save,
              logger);
      dialog
          .showAndWait()
          .ifPresent(
              transaction -> {
                if (!transactionsTable.getItems().contains(transaction)) {
                  transactionMessage.setText(
                      "Transaction saved. It’s outside the current date range.");
                }
              });
    } catch (PersistenceException ex) {
      logger.error("Could not load categories: " + ex.getMessage());
      transactionMessage.setText("Could not load transaction categories.");
    }
  }

  private ListCell<DateRange> createDateRangeCell() {
    return new ListCell<>() {
      @Override
      protected void updateItem(DateRange range, boolean empty) {
        super.updateItem(range, empty);
        if (empty || range == null) {
          setText(null);
        } else {
          setText(
              switch (range) {
                case ALL -> "All";
                case TODAY -> "Today";
                case YESTERDAY -> "Yesterday";
                case LAST_7_DAYS -> "Last 7 days";
                case LAST_30_DAYS -> "Last 30 days";
                case THIS_MONTH -> "This month";
              });
        }
      }
    };
  }

  private void subscribeAndRefresh() {
    try {
      page = services.transactions().loadTransactionsPage();
    } catch (PersistenceException ex) {
      logger.error("Could not load transactions: " + ex.getMessage());
      transactionMessage.setText("Could not load your transactions.");
      return;
    }
    dateRangeSelect.getSelectionModel().select(page.getDateRange());
    transactionsSub = page.onVisibleTransactionsChange(transactionsTable.getItems()::setAll);
    transactionsTable.getItems().setAll(page.getVisibleTransactions());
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
