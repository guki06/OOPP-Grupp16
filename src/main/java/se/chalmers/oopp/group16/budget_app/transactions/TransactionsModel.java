package se.chalmers.oopp.group16.budget_app.transactions;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import se.chalmers.oopp.group16.budget_app.utils.DateFormatter;
import se.chalmers.oopp.group16.budget_app.utils.MoneyFormatter;
import se.chalmers.oopp.group16.budget_app.utils.observers.ObservableList;
import se.chalmers.oopp.group16.budget_app.utils.observers.ObservableValue;
import se.chalmers.oopp.group16.budget_app.utils.observers.Subscription;

public class TransactionsModel {
  private final ObservableList<Transaction> transactions;
  private final ObservableValue<DateRange> dateRange = new ObservableValue<>(DateRange.ALL);
  private final Clock clock;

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
    this(transactions, Clock.systemDefaultZone());
  }

  public TransactionsModel(ObservableList<Transaction> transactions, Clock clock) {
    this.transactions = transactions;
    this.clock = clock;
  }

  public static TransactionsModel dummyModel() {
    return dummyModel(Clock.systemDefaultZone());
  }

  public static TransactionsModel dummyModel(Clock clock) {
    LocalDate today = LocalDate.now(clock);
    var transactions = new ObservableList<Transaction>();
    transactions.add(new Transaction(today, "Maestro", "Travel refund", "Travel", 3_200_000));
    transactions.add(new Transaction(today, "Maestro", "Lunch", "Food", -146_000));
    transactions.add(new Transaction(today.minusDays(1), "Visa", "Groceries", "Food", -523_500));
    transactions.add(
        new Transaction(today.minusDays(2), "Maestro", "Bus ticket", "Travel", -36_000));
    transactions.add(new Transaction(today.minusDays(3), "Visa", "Coffee", "Food", -42_500));
    transactions.add(
        new Transaction(today.minusDays(4), "Maestro", "Salary", "Income", 25_000_000));
    transactions.add(
        new Transaction(today.minusDays(5), "Visa", "Cinema", "Entertainment", -159_000));
    transactions.add(new Transaction(today.minusDays(6), "Maestro", "Rent", "Housing", -7_500_000));
    transactions.add(
        new Transaction(today.minusDays(7), "Visa", "Train ticket", "Travel", -295_750));
    transactions.add(new Transaction(today.minusDays(8), "Maestro", "Refund", "Shopping", 349_900));
    return new TransactionsModel(transactions, clock);
  }

  public List<Transaction> getTransactions() {
    return transactions.get();
  }

  public DateRange getDateRange() {
    return dateRange.get();
  }

  void setDateRange(DateRange range) {
    dateRange.set(Objects.requireNonNull(range, "range"));
  }

  public List<Transaction> getVisibleTransactions() {
    LocalDate today = LocalDate.now(clock);
    return transactions.get().stream()
        .filter(transaction -> dateRange.get().includes(transaction.date(), today))
        .toList();
  }

  public Subscription onVisibleTransactionsChange(Consumer<List<Transaction>> listener) {
    var transactionsSub =
        transactions.subscribe(items -> listener.accept(getVisibleTransactions()));
    var rangeSub = dateRange.subscribe(range -> listener.accept(getVisibleTransactions()));
    return () -> {
      transactionsSub.unsubscribe();
      rangeSub.unsubscribe();
    };
  }

  void removeTransaction(Transaction transaction) {
    transactions.remove(transaction);
  }

  public Subscription onTransactionsChange(Consumer<List<Transaction>> listener) {
    return transactions.subscribe(listener);
  }
}
