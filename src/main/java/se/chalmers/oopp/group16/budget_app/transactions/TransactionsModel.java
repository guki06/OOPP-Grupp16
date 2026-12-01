package se.chalmers.oopp.group16.budget_app.transactions;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import se.chalmers.oopp.group16.budget_app.utils.DateFormatter;
import se.chalmers.oopp.group16.budget_app.utils.MoneyFormatter;
import se.chalmers.oopp.group16.budget_app.utils.observers.ObservableList;
import se.chalmers.oopp.group16.budget_app.utils.observers.Subscription;

public class TransactionsModel {
  private final ObservableList<Transaction> transactions;

  public record Transaction(
      LocalDate date, String account, String notes, String category, int amount) {
    public Transaction {
      Objects.requireNonNull(date, "date");
    }

    public Transaction(String date, String account, String notes, String category, int amount) {
      this(DateFormatter.parse(date), account, notes, category, amount);
    }

    public String formattedDate() {
      return DateFormatter.format(date);
    }

    public String formattedAmount() {
      return MoneyFormatter.format(amount);
    }
  }

  public TransactionsModel(ObservableList<Transaction> transactions) {
    this.transactions = transactions;
  }

  public static TransactionsModel dummyModel() {
    var transactions = new ObservableList<Transaction>();
    transactions.add(new Transaction("1 Dec 26", "Maestro", "Travel refund", "Travel", 3_200_000));
    transactions.add(new Transaction("1 Dec 26", "Maestro", "Lunch", "Food", -146_000));
    transactions.add(new Transaction("30 Nov 26", "Visa", "Groceries", "Food", -523_500));
    transactions.add(new Transaction("29 Nov 26", "Maestro", "Bus ticket", "Travel", -36_000));
    transactions.add(new Transaction("28 Nov 26", "Visa", "Coffee", "Food", -42_500));
    transactions.add(new Transaction("27 Nov 26", "Maestro", "Salary", "Income", 25_000_000));
    transactions.add(new Transaction("26 Nov 26", "Visa", "Cinema", "Entertainment", -159_000));
    transactions.add(new Transaction("25 Nov 26", "Maestro", "Rent", "Housing", -7_500_000));
    transactions.add(new Transaction("24 Nov 26", "Visa", "Train ticket", "Travel", -295_750));
    transactions.add(new Transaction("23 Nov 26", "Maestro", "Refund", "Shopping", 349_900));
    return new TransactionsModel(transactions);
  }

  public List<Transaction> getTransactions() {
    return transactions.get();
  }

  void removeTransaction(Transaction transaction) {
    transactions.remove(transaction);
  }

  public Subscription onTransactionsChange(Consumer<List<Transaction>> listener) {
    return transactions.subscribe(listener);
  }
}
