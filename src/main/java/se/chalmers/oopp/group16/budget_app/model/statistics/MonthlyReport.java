package se.chalmers.oopp.group16.budget_app.model.statistics;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.transactions.Transaction;

/** Income, expenses and category spending for one calendar month. */
public final class MonthlyReport {
  private final YearMonth month;
  private final List<Transaction> transactions;
  private final Amount totalIncome;
  private final Amount totalExpenses;
  private final List<Amount> dailyExpenses;

  /** Builds a report from the given transactions, ignoring those outside {@code month}. */
  public MonthlyReport(YearMonth month, Collection<Transaction> transactions) {
    this.month = Objects.requireNonNull(month, "month");
    this.transactions =
        transactions.stream().filter(transaction -> transaction.belongsTo(month)).toList();

    var daily = new ArrayList<>(Collections.nCopies(month.lengthOfMonth(), Amount.ZERO));
    Amount income = Amount.ZERO;
    Amount expenses = Amount.ZERO;
    for (Transaction transaction : this.transactions) {
      Amount amount = transaction.amount();
      if (amount.isNegative()) {
        expenses = expenses.add(amount.abs());
        int day = transaction.date().getDayOfMonth() - 1;
        daily.set(day, daily.get(day).add(amount.abs()));
      } else {
        income = income.add(amount);
      }
    }
    this.totalIncome = income;
    this.totalExpenses = expenses;
    this.dailyExpenses = List.copyOf(daily);
  }

  public YearMonth month() {
    return month;
  }

  /** The total earned this month. */
  public Amount totalIncome() {
    return totalIncome;
  }

  /** The total spent this month, as a positive amount. */
  public Amount totalExpenses() {
    return totalExpenses;
  }

  /** Income minus expenses; negative when more was spent than earned. */
  public Amount result() {
    return totalIncome.subtract(totalExpenses);
  }

  /**
   * How much of the month's income has been spent, in percent. It is 100 when there are expenses
   * but no income, and can be over 100 when spending exceeds income.
   */
  public double spendingPercentage() {
    if (totalIncome.isZero()) {
      return totalExpenses.isZero() ? 0 : 100;
    }
    return totalExpenses.percentageOf(totalIncome);
  }

  /**
   * The amount spent on each day of the month, as positive amounts. Index 0 is the first day and
   * the list has one entry per day in the month.
   */
  public List<Amount> dailyExpenses() {
    return dailyExpenses;
  }

  /** How this month's expenses are distributed over categories. */
  public CategoryBreakdown categoryBreakdown() {
    return new CategoryBreakdown(transactions);
  }

  /** Whether anything was registered this month. */
  public boolean hasTransactions() {
    return !transactions.isEmpty();
  }
}
