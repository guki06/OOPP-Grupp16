package se.chalmers.oopp.group16.budget_app.model.budget;

import java.time.Clock;
import java.time.YearMonth;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.Category;
import se.chalmers.oopp.group16.budget_app.model.statistics.CategoryBreakdown;
import se.chalmers.oopp.group16.budget_app.model.transactions.Transaction;
import se.chalmers.oopp.group16.budget_app.model.transactions.TransactionLedger;
import se.chalmers.oopp.group16.budget_app.utils.observers.ObservableList;
import se.chalmers.oopp.group16.budget_app.utils.observers.Subscription;

/**
 * Monthly spending limits per category, evaluated against a transaction ledger. Only expenses in
 * the given month count towards a limit; the current month comes from the clock.
 */
public class Budget {
  private final TransactionLedger ledger;
  private final Clock clock;
  private final ObservableList<BudgetLimit> limits = new ObservableList<>();

  /** Creates a budget without limits that evaluates spending in {@code ledger}. */
  public Budget(TransactionLedger ledger, Clock clock) {
    this(ledger, clock, List.of());
  }

  /**
   * Creates a budget with stored limits, for example loaded from the database. A later limit for
   * the same category replaces an earlier one.
   */
  public Budget(TransactionLedger ledger, Clock clock, List<BudgetLimit> initialLimits) {
    this.ledger = Objects.requireNonNull(ledger, "ledger");
    this.clock = Objects.requireNonNull(clock, "clock");
    initialLimits.forEach(this::addLimit);
  }

  /** Returns a snapshot of the current limits. */
  public List<BudgetLimit> getLimits() {
    return List.copyOf(limits.get());
  }

  /** Returns the limit for {@code category}, or empty when it has none. */
  private Optional<BudgetLimit> getLimit(Category category) {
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
    return spendingIn(month).spentOn(category);
  }

  /** The expenses in {@code month}, summed per category. */
  private CategoryBreakdown spendingIn(YearMonth month) {
    List<Transaction> inMonth =
        ledger.getTransactions().stream()
            .filter(transaction -> transaction.belongsTo(month))
            .toList();
    return new CategoryBreakdown(inMonth);
  }

  /**
   * One row per category in {@code categories} or with a limit, with this month's spending, most
   * urgent first (see {@link CategoryBudget#MOST_URGENT_FIRST}).
   */
  public List<CategoryBudget> overview(Collection<Category> categories) {
    YearMonth thisMonth = YearMonth.now(clock);
    CategoryBreakdown spentThisMonth = spendingIn(thisMonth);
    CategoryBreakdown spentLastMonth = spendingIn(thisMonth.minusMonths(1));
    Set<Category> all = new LinkedHashSet<>(categories);
    limits.get().forEach(limit -> all.add(limit.category()));
    return all.stream()
        .map(
            category ->
                new CategoryBudget(
                    category,
                    spentThisMonth.spentOn(category),
                    spentLastMonth.spentOn(category),
                    getLimit(category)))
        .sorted(CategoryBudget.MOST_URGENT_FIRST)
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
