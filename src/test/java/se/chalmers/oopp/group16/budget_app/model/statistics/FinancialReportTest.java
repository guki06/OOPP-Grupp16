package se.chalmers.oopp.group16.budget_app.model.statistics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static se.chalmers.oopp.group16.budget_app.model.transactions.TestTransactions.expense;
import static se.chalmers.oopp.group16.budget_app.model.transactions.TestTransactions.income;
import static se.chalmers.oopp.group16.budget_app.model.transactions.TestTransactions.kronor;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.Test;
import se.chalmers.oopp.group16.budget_app.model.Amount;

class FinancialReportTest {
  @Test
  void generatesTwelveConsecutiveMonthsEndingWithTheCurrentMonth() {
    var report = new FinancialReport(List.of(), LocalDate.of(2026, 12, 13));

    List<YearMonth> months = report.lastTwelveMonths().stream().map(MonthlyReport::month).toList();

    assertEquals(12, months.size());
    assertEquals(YearMonth.of(2026, 1), months.get(0));
    assertEquals(YearMonth.of(2026, 12), months.get(11));
    for (int i = 1; i < months.size(); i++) {
      assertEquals(months.get(i - 1).plusMonths(1), months.get(i));
    }
  }

  @Test
  void includesMonthsWithoutTransactions() {
    var report =
        new FinancialReport(
            List.of(income("2026-03-10", 1000), expense("2026-12-01", "Food", 200)),
            LocalDate.of(2026, 12, 13));

    List<MonthlyReport> months = report.lastTwelveMonths();

    assertEquals(kronor(1000), months.get(2).result());
    assertEquals(kronor(-200), months.get(11).result());
    assertFalse(months.get(5).hasTransactions());
    assertEquals(Amount.ZERO, months.get(5).result());
  }

  @Test
  void spansTheYearBoundary() {
    var report =
        new FinancialReport(
            List.of(expense("2025-03-31", "Food", 10), income("2026-02-01", 100)),
            LocalDate.of(2026, 2, 15));

    List<MonthlyReport> months = report.lastTwelveMonths();

    assertEquals(YearMonth.of(2025, 3), months.get(0).month());
    assertEquals(YearMonth.of(2026, 2), months.get(11).month());
    assertEquals(kronor(-10), months.get(0).result());
    assertEquals(kronor(100), months.get(11).result());
  }

  @Test
  void ignoresTransactionsOlderThanTwelveMonths() {
    var report =
        new FinancialReport(List.of(expense("2025-12-31", "Food", 10)), LocalDate.of(2026, 12, 1));

    report.lastTwelveMonths().forEach(month -> assertFalse(month.hasTransactions()));
  }

  @Test
  void currentMonthFollowsTheReferenceDate() {
    var report = new FinancialReport(List.of(income("2026-06-05", 300)), LocalDate.of(2026, 6, 30));

    assertEquals(YearMonth.of(2026, 6), report.currentMonth().month());
    assertEquals(kronor(300), report.currentMonth().totalIncome());
  }
}
