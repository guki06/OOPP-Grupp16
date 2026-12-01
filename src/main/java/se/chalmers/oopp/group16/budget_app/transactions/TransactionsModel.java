package se.chalmers.oopp.group16.budget_app.transactions;

import java.util.List;
import java.util.function.Consumer;
import se.chalmers.oopp.group16.budget_app.utils.observers.ObservableList;
import se.chalmers.oopp.group16.budget_app.utils.observers.Subscription;

public class TransactionsModel {
  private final ObservableList<Transaction> transactions;

  public record Transaction(
      String date, String account, String notes, String category, String amount) {}

  public TransactionsModel(ObservableList<Transaction> transactions) {
    this.transactions = transactions;
  }

  public static TransactionsModel dummyModel() {
    var transactions = new ObservableList<Transaction>();
    transactions.add(new Transaction("1 Dec 26", "Maestro", "Lorem ipsum", "Resor", "3 200"));
    transactions.add(new Transaction("1 Dec 26", "Maestro", "Lorem ipsum", "Mat", "-146"));
    return new TransactionsModel(transactions);
  }

  public List<Transaction> getTransactions() {
    return transactions.get();
  }

  public Subscription onTransactionsChange(Consumer<List<Transaction>> listener) {
    return transactions.subscribe(listener);
  }
}
