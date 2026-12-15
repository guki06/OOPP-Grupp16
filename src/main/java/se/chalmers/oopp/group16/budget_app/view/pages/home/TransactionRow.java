package se.chalmers.oopp.group16.budget_app.view.pages.home;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import se.chalmers.oopp.group16.budget_app.model.transactions.Transaction;
import se.chalmers.oopp.group16.budget_app.utils.DateFormatter;
import se.chalmers.oopp.group16.budget_app.utils.MoneyFormatter;
import se.chalmers.oopp.group16.budget_app.utils.ViewLoader;

/** One transaction in a list on the home page: its category, date and amount. */
public class TransactionRow extends HBox {
  private static final String UNCATEGORIZED = "Uncategorized";

  @FXML private Label categoryLabel;
  @FXML private Label dateLabel;
  @FXML private Label amountLabel;

  public TransactionRow(Transaction transaction) {
    ViewLoader.loadComponent(this, getClass().getResource("TransactionRow.fxml"));
    categoryLabel.setText(
        transaction.category() == null ? UNCATEGORIZED : transaction.category().name());
    dateLabel.setText(DateFormatter.format(transaction.date()));
    amountLabel.setText(MoneyFormatter.format(transaction.amount().abs()) + " kr");
  }
}
