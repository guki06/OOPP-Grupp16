package se.chalmers.oopp.group16.budget_app.model.transactions;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.Category;
import se.chalmers.oopp.group16.budget_app.utils.observers.ObservableList;
import se.chalmers.oopp.group16.budget_app.utils.observers.ObservableValue;
import se.chalmers.oopp.group16.budget_app.utils.observers.Subscription;

public class TransactionsModel {
  private static final Comparator<Transaction> NEWEST_FIRST =
      Comparator.comparing(Transaction::date).thenComparingLong(Transaction::id).reversed();

  private final ObservableList<Transaction> transactions;
  private final ObservableValue<DateRange> dateRange = new ObservableValue<>(DateRange.ALL);
  private final Clock clock;

  public record Transaction(
      long id, LocalDate date, String account, String notes, Category category, Amount amount) {
    public Transaction {
      Objects.requireNonNull(date, "date");
      Objects.requireNonNull(amount, "amount");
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

  public void setDateRange(DateRange range) {
    dateRange.set(Objects.requireNonNull(range, "range"));
  }

  public List<Transaction> getVisibleTransactions() {
    LocalDate today = LocalDate.now(clock);
    return transactions.get().stream()
        .filter(transaction -> dateRange.get().includes(transaction.date(), today))
        .sorted(NEWEST_FIRST)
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

  public void removeTransaction(Transaction transaction) {
    transactions.remove(transaction);
  }

  public void addTransaction(Transaction transaction) {
    transactions.add(transaction);
  }

  public void replaceTransaction(Transaction transaction) {
    var items = transactions.get();
    for (int index = 0; index < items.size(); index++) {
      if (items.get(index).id() == transaction.id()) {
        transactions.set(index, transaction);
        return;
      }
    }
  }

  public Subscription onTransactionsChange(Consumer<List<Transaction>> listener) {
    return transactions.subscribe(listener);
  }
}
