package se.chalmers.oopp.group16.budget_app.model.transactions;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import se.chalmers.oopp.group16.budget_app.utils.observers.ObservableValue;
import se.chalmers.oopp.group16.budget_app.utils.observers.Subscription;

/**
 * The date range chosen on the transactions page. It only selects what that page shows and never
 * changes the ledger, so other pages always see the full history.
 */
public class TransactionFilter {
  private final TransactionLedger ledger;
  private final Clock clock;
  private final ObservableValue<DateRange> dateRange = new ObservableValue<>(DateRange.ALL);

  public TransactionFilter(TransactionLedger ledger, Clock clock) {
    this.ledger = ledger;
    this.clock = clock;
  }

  /** The chosen range; {@link DateRange#ALL} from the start. */
  public DateRange getDateRange() {
    return dateRange.get();
  }

  /** Chooses a new range and notifies observers of the visible transactions. */
  public void setDateRange(DateRange range) {
    dateRange.set(Objects.requireNonNull(range, "range"));
  }

  /** The ledger's transactions within the chosen range, newest first. */
  public List<Transaction> getVisibleTransactions() {
    return ledger.getTransactions(dateRange.get(), LocalDate.now(clock));
  }

  /** Notifies {@code listener} when the ledger or the chosen range changes. */
  public Subscription onVisibleTransactionsChange(Consumer<List<Transaction>> listener) {
    var ledgerSub = ledger.onChange(items -> listener.accept(getVisibleTransactions()));
    var rangeSub = dateRange.subscribe(range -> listener.accept(getVisibleTransactions()));
    return () -> {
      ledgerSub.unsubscribe();
      rangeSub.unsubscribe();
    };
  }
}
