package se.chalmers.oopp.group16.budget_app.model.home;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import se.chalmers.oopp.group16.budget_app.model.statistics.CategoryBreakdown.CategoryTotal;
import se.chalmers.oopp.group16.budget_app.model.statistics.FinancialReport;
import se.chalmers.oopp.group16.budget_app.model.statistics.MonthlyReport;
import se.chalmers.oopp.group16.budget_app.model.transactions.Transaction;
import se.chalmers.oopp.group16.budget_app.model.transactions.TransactionLedger;
import se.chalmers.oopp.group16.budget_app.utils.observers.Subscription;

/**
 * The state of one home page: a summary of this month, the categories with the most spending and
 * the latest incomes and expenses. A new model is loaded each time the page is opened.
 */
public class HomePageModel {
  private final TransactionLedger ledger;
  private final Clock clock;

  public HomePageModel(TransactionLedger ledger, Clock clock) {
    this.ledger = Objects.requireNonNull(ledger, "ledger");
    this.clock = Objects.requireNonNull(clock, "clock");
  }

  /** The transactions of this page, which the service updates after registering an entry. */
  public TransactionLedger ledger() {
    return ledger;
  }

  /** At most {@code limit} incomes, newest first. */
  public List<Transaction> recentIncomes(int limit) {
    return ledger.getRecentIncomes(limit);
  }

  /** At most {@code limit} expenses, newest first. */
  public List<Transaction> recentExpenses(int limit) {
    return ledger.getRecentExpenses(limit);
  }

  /** At most {@code limit} categories with the most spending this month, largest first. */
  public List<CategoryTotal> mostSpentCategories(int limit) {
    return currentMonth().categoryBreakdown().totals().stream().limit(limit).toList();
  }

  /** Income, expenses and result for the current month. */
  public MonthlyReport currentMonth() {
    return new FinancialReport(ledger.getTransactions(), LocalDate.now(clock)).currentMonth();
  }

  /** Notifies {@code listener} after every change to the transactions. */
  public Subscription onChange(Runnable listener) {
    return ledger.onChange(items -> listener.run());
  }
}
