package se.chalmers.oopp.group16.budget_app.model.budget;

import java.time.YearMonth;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.Category;
import se.chalmers.oopp.group16.budget_app.model.statistics.CategoryBreakdown;
import se.chalmers.oopp.group16.budget_app.model.transactions.Transaction;
import se.chalmers.oopp.group16.budget_app.model.transactions.TransactionLedger;
import se.chalmers.oopp.group16.budget_app.utils.observers.ObservableList;
import se.chalmers.oopp.group16.budget_app.utils.observers.Subscription;

/**
 * Monthly spending limits per category, evaluated against the shared transaction ledger. Only
 * expenses in the given month count towards a limit.
 */
public class Budget {
  private final TransactionLedger ledger;
  private final ObservableList<BudgetLimit> limits = new ObservableList<>();

  /** Creates a budget without limits that evaluates spending in {@code ledger}. */
  public Budget(TransactionLedger ledger) {
    this(ledger, List.of());
  }

  /**
   * Creates a budget with stored limits, for example loaded from the database. A later limit for
   * the same category replaces an earlier one.
   */
  public Budget(TransactionLedger ledger, List<BudgetLimit> initialLimits) {
    this.ledger = Objects.requireNonNull(ledger, "ledger");
    initialLimits.forEach(this::addLimit);
  }

  /** Returns a snapshot of the current limits. */
  public List<BudgetLimit> getLimits() {
    return List.copyOf(limits.get());
  }

  /** Returns the limit for {@code category}, or empty when it has none. */
  public Optional<BudgetLimit> getLimit(Category category) {
    return limits.get().stream().filter(limit -> limit.category().equals(category)).findFirst();
  }

  /** Adds a limit, replacing any earlier limit for the same category. */
  public void addLimit(BudgetLimit limit) {
    Objects.requireNonNull(limit, "limit");
    var items = limits.get();
    for (int index = 0; index < items.size(); index++) {
      if (items.get(index).category().equals(limit.category())) {
        limits.set(index, limit);
        return;
      }
    }
    limits.add(limit);
  }

  /** Removes the limit for {@code category}; does nothing when it has none. */
  public void removeLimit(Category category) {
    getLimit(category).ifPresent(limits::remove);
  }

  /** The amount spent in {@code category} during {@code month}, as a positive amount. */
  public Amount getSpent(Category category, YearMonth month) {
    List<Transaction> inMonth =
        ledger.getTransactions(category).stream()
            .filter(transaction -> transaction.belongsTo(month))
            .toList();
    return new CategoryBreakdown(inMonth).spentOn(category);
  }

  /**
   * What is left of the limit for {@code category} in {@code month}, or empty when the category has
   * no limit. Negative when the limit is exceeded.
   */
  public Optional<Amount> getRemaining(Category category, YearMonth month) {
    return getLimit(category).map(limit -> limit.remaining(getSpent(category, month)));
  }

  /** Returns the limits whose spending in {@code month} is over the limit. */
  public List<BudgetLimit> getExceededLimits(YearMonth month) {
    return limits.get().stream()
        .filter(limit -> limit.isExceeded(getSpent(limit.category(), month)))
        .toList();
  }

  /** Notifies {@code listener} when a limit or any transaction changes. */
  public Subscription onChange(Runnable listener) {
    var limitsSub = limits.subscribe(items -> listener.run());
    var ledgerSub = ledger.onChange(items -> listener.run());
    return () -> {
      limitsSub.unsubscribe();
      ledgerSub.unsubscribe();
    };
  }
}
