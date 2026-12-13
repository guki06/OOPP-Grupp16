package se.chalmers.oopp.group16.budget_app.model.statistics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static se.chalmers.oopp.group16.budget_app.model.transactions.TestTransactions.expense;
import static se.chalmers.oopp.group16.budget_app.model.transactions.TestTransactions.income;
import static se.chalmers.oopp.group16.budget_app.model.transactions.TestTransactions.kronor;
import static se.chalmers.oopp.group16.budget_app.model.transactions.TestTransactions.transaction;

import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.Test;
import se.chalmers.oopp.group16.budget_app.model.Amount;

class MonthlyReportTest {
  private static final YearMonth DECEMBER = YearMonth.of(2026, 12);

  @Test
  void calculatesTotalIncome() {
    var report =
        new MonthlyReport(
            DECEMBER,
            List.of(
                income("2026-12-01", 1000),
                income("2026-12-25", 500),
                expense("2026-12-02", "Food", 99)));

    assertEquals(kronor(1500), report.totalIncome());
  }

  @Test
  void calculatesTotalExpensesAsPositiveAmount() {
    var report =
        new MonthlyReport(
            DECEMBER,
            List.of(
                expense("2026-12-01", "Food", 100),
                transaction("2026-12-02", "Food", -12_500),
                income("2026-12-03", 1000)));

    assertEquals(Amount.fromMilliunits(112_500), report.totalExpenses());
  }

  @Test
  void positiveResultWhenEarningMoreThanSpending() {
    var report =
        new MonthlyReport(
            DECEMBER, List.of(income("2026-12-01", 1000), expense("2026-12-02", "Food", 300)));

    assertEquals(kronor(700), report.result());
  }

  @Test
  void negativeResultWhenSpendingMoreThanEarning() {
    var report =
        new MonthlyReport(
            DECEMBER, List.of(income("2026-12-01", 100), expense("2026-12-02", "Rent", 400)));

    assertEquals(kronor(-300), report.result());
  }

  @Test
  void calculatesExpensesPerDay() {
    var report =
        new MonthlyReport(
            DECEMBER,
            List.of(
                expense("2026-12-01", "Food", 10),
                expense("2026-12-01", "Fun", 5),
                expense("2026-12-31", "Food", 7),
                income("2026-12-15", 1000)));

    List<Amount> daily = report.dailyExpenses();
    assertEquals(31, daily.size());
    assertEquals(kronor(15), daily.get(0));
    assertEquals(Amount.ZERO, daily.get(14));
    assertEquals(kronor(7), daily.get(30));
  }

  @Test
  void hasTwentyNineDaysInFebruaryOfALeapYear() {
    var report =
        new MonthlyReport(YearMonth.of(2028, 2), List.of(expense("2028-02-29", "Food", 42)));

    assertEquals(29, report.dailyExpenses().size());
    assertEquals(kronor(42), report.dailyExpenses().get(28));
    assertEquals(28, new MonthlyReport(YearMonth.of(2027, 2), List.of()).dailyExpenses().size());
  }

  @Test
  void excludesTransactionsFromOtherMonths() {
    var report =
        new MonthlyReport(
            DECEMBER,
            List.of(
                expense("2026-11-30", "Food", 100),
                income("2027-01-01", 1000),
                expense("2025-12-15", "Food", 50),
                expense("2026-12-15", "Food", 10)));

    assertEquals(kronor(10), report.totalExpenses());
    assertEquals(Amount.ZERO, report.totalIncome());
    assertEquals(1, report.categoryBreakdown().totals().size());
  }

  @Test
  void emptyMonthHasZeroTotals() {
    var report = new MonthlyReport(DECEMBER, List.of());

    assertFalse(report.hasTransactions());
    assertEquals(Amount.ZERO, report.result());
    assertTrue(report.categoryBreakdown().isEmpty());
  }
}
