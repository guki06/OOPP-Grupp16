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
      long id,
      LocalDate date,
      String account,
      String notes,
      String category,
      long amountMilliunits) {
    public Transaction {
      Objects.requireNonNull(date, "date");
    }

    public String formattedDate() {
      return DateFormatter.format(date);
    }

    public String formattedAmount() {
      return MoneyFormatter.format(amountMilliunits);
    }
  }

  public TransactionsModel(List<Transaction> initialTransactions) {
    this(new ObservableList<>(), Clock.systemDefaultZone());
    initialTransactions.forEach(transactions::add);
  }

  public TransactionsModel(ObservableList<Transaction> transactions, Clock clock) {
    this.transactions = transactions;
    this.clock = clock;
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
