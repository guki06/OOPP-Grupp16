package se.chalmers.oopp.group16.budget_app.model.statistics;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import se.chalmers.oopp.group16.budget_app.model.transactions.Transaction;

/** Monthly summaries of the transaction history, relative to a reference date. */
public final class FinancialReport {
  /** The number of months in {@link #lastTwelveMonths()}. */
  public static final int MONTHS_IN_OVERVIEW = 12;

  private final List<Transaction> transactions;
  private final LocalDate referenceDate;

  /**
   * @param transactions the full transaction history, not a filtered view of it
   * @param referenceDate the date treated as today, which decides the current month
   */
  public FinancialReport(Collection<Transaction> transactions, LocalDate referenceDate) {
    this.transactions = List.copyOf(transactions);
    this.referenceDate = Objects.requireNonNull(referenceDate, "referenceDate");
  }

  public LocalDate referenceDate() {
    return referenceDate;
  }

  /** The report for the month of the reference date. */
  public MonthlyReport currentMonth() {
    return forMonth(YearMonth.from(referenceDate));
  }

  /** The report for any {@code month}, also one without transactions. */
  private MonthlyReport forMonth(YearMonth month) {
    return new MonthlyReport(month, transactions);
  }

  /**
   * One report for each of the last twelve months, oldest first and ending with the current month.
   * Months without transactions are included with zero totals.
   */
  public List<MonthlyReport> lastTwelveMonths() {
    YearMonth current = YearMonth.from(referenceDate);
    var reports = new ArrayList<MonthlyReport>(MONTHS_IN_OVERVIEW);
    for (int monthsAgo = MONTHS_IN_OVERVIEW - 1; monthsAgo >= 0; monthsAgo--) {
      reports.add(forMonth(current.minusMonths(monthsAgo)));
    }
    return List.copyOf(reports);
  }
}
