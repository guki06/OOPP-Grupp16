package se.chalmers.oopp.group16.budget_app.model.statistics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static se.chalmers.oopp.group16.budget_app.model.transactions.TestTransactions.expense;
import static se.chalmers.oopp.group16.budget_app.model.transactions.TestTransactions.income;
import static se.chalmers.oopp.group16.budget_app.model.transactions.TestTransactions.kronor;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.Category;
import se.chalmers.oopp.group16.budget_app.model.statistics.CategoryBreakdown.CategoryTotal;

class CategoryBreakdownTest {
  @Test
  void groupsExpensesByCategoryAndIgnoresIncome() {
    var breakdown =
        new CategoryBreakdown(
            List.of(
                expense("2026-12-01", "Food", 100),
                expense("2026-12-02", "food", 50),
                expense("2026-12-03", "Rent", 400),
                income("2026-12-04", 10_000)));

    assertEquals(
        List.of("Rent", "Food"),
        breakdown.totals().stream().map(total -> total.category().orElseThrow().name()).toList());
    assertEquals(kronor(150), breakdown.totals().get(1).spent());
    assertEquals(kronor(550), breakdown.totalSpent());
  }

  @Test
  void largestCategoryHasTheMostSpending() {
    var breakdown =
        new CategoryBreakdown(
            List.of(expense("2026-12-01", "Food", 100), expense("2026-12-02", "Rent", 400)));

    CategoryTotal largest = breakdown.largest().orElseThrow();
    assertEquals(Optional.of(new Category("Rent")), largest.category());
    assertEquals(kronor(400), largest.spent());
  }

  @Test
  void calculatesPercentagesOfTotalSpending() {
    var breakdown =
        new CategoryBreakdown(
            List.of(
                expense("2026-12-01", "Food", 100),
                expense("2026-12-02", "Rent", 200),
                expense("2026-12-03", "Fun", 100)));

    assertEquals(50.0, breakdown.totals().get(0).percentage(), 1e-9);
    assertEquals(25.0, breakdown.totals().get(1).percentage(), 1e-9);
    assertEquals(
        100.0, breakdown.totals().stream().mapToDouble(CategoryTotal::percentage).sum(), 1e-9);
  }

  @Test
  void equalSpendingIsOrderedByNameSoTheLargestIsStable() {
    var breakdown =
        new CategoryBreakdown(
            List.of(expense("2026-12-01", "Travel", 100), expense("2026-12-02", "Books", 100)));

    assertEquals(Optional.of(new Category("Books")), breakdown.largest().orElseThrow().category());
    assertEquals(50.0, breakdown.totals().get(1).percentage(), 1e-9);
  }

  @Test
  void groupsUncategorizedExpensesTogether() {
    var breakdown =
        new CategoryBreakdown(
            List.of(
                expense("2026-12-01", null, 30),
                expense("2026-12-02", null, 20),
                expense("2026-12-03", "Food", 10)));

    CategoryTotal uncategorized = breakdown.totals().get(0);
    assertTrue(uncategorized.isUncategorized());
    assertEquals(Optional.empty(), uncategorized.category());
    assertEquals(kronor(50), uncategorized.spent());
  }

  @Test
  void handlesNoTransactions() {
    var breakdown = new CategoryBreakdown(List.of());

    assertTrue(breakdown.isEmpty());
    assertTrue(breakdown.largest().isEmpty());
    assertEquals(Amount.ZERO, breakdown.totalSpent());
  }

  @Test
  void handlesOnlyIncome() {
    var breakdown = new CategoryBreakdown(List.of(income("2026-12-01", 500)));

    assertTrue(breakdown.isEmpty());
  }
}
