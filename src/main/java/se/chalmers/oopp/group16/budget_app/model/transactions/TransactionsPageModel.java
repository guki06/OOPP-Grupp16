package se.chalmers.oopp.group16.budget_app.model.transactions;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import se.chalmers.oopp.group16.budget_app.utils.observers.ObservableValue;
import se.chalmers.oopp.group16.budget_app.utils.observers.Subscription;

/**
 * The state of one transactions page: the transactions it loaded and the date range the user chose.
 * A new model is loaded each time the page is opened, so it never affects what other pages show.
 */
public class TransactionsPageModel {
  private final TransactionLedger ledger;
  private final Clock clock;
  private final ObservableValue<DateRange> dateRange = new ObservableValue<>(DateRange.ALL);

  public TransactionsPageModel(TransactionLedger ledger, Clock clock) {
    this.ledger = Objects.requireNonNull(ledger, "ledger");
    this.clock = Objects.requireNonNull(clock, "clock");
  }

  /** The transactions of this page, which the service updates after saving a change. */
  public TransactionLedger ledger() {
    return ledger;
  }

  /** The chosen range; {@link DateRange#ALL} from the start. */
  public DateRange getDateRange() {
    return dateRange.get();
  }

  /** Chooses a new range and notifies observers of the visible transactions. */
  public void setDateRange(DateRange range) {
    dateRange.set(Objects.requireNonNull(range, "range"));
  }

  /** The transactions within the chosen range, newest first. */
  public List<Transaction> getVisibleTransactions() {
    return ledger.getTransactions(dateRange.get(), LocalDate.now(clock));
  }

  /** Notifies {@code listener} when the transactions or the chosen range change. */
  public Subscription onVisibleTransactionsChange(Consumer<List<Transaction>> listener) {
    var ledgerSub = ledger.onChange(items -> listener.accept(getVisibleTransactions()));
    var rangeSub = dateRange.subscribe(range -> listener.accept(getVisibleTransactions()));
    return () -> {
      ledgerSub.unsubscribe();
      rangeSub.unsubscribe();
    };
  }
}
