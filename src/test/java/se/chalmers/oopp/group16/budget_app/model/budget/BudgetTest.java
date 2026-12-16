package se.chalmers.oopp.group16.budget_app.model.budget;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static se.chalmers.oopp.group16.budget_app.model.transactions.TestTransactions.kronor;
import static se.chalmers.oopp.group16.budget_app.model.transactions.TestTransactions.withId;

import java.time.Clock;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.Category;
import se.chalmers.oopp.group16.budget_app.model.transactions.TransactionLedger;

class BudgetTest {
  private static final YearMonth DECEMBER = YearMonth.of(2026, 12);
  private static final Category FOOD = Category.of("Food");
  private static final Category TRANSPORT = Category.of("Transport");
  private static final Clock MID_DECEMBER = clockAt("2026-12-15T12:00:00Z");

  private TransactionLedger ledger;
  private Budget budget;

  @BeforeEach
  void setUp() {
    ledger =
        TransactionLedger.of(
            List.of(
                withId(1, "2026-12-02", "Food", -200),
                withId(2, "2026-12-09", "Food", -300),
                withId(3, "2026-12-04", "Transport", -100),
                withId(4, "2026-12-01", "Food", 50),
                withId(5, "2026-11-30", "Food", -999)));
    budget = new Budget(ledger, MID_DECEMBER);
    budget.addLimit(BudgetLimit.of(FOOD, kronor(1000)));
  }

  private static Clock clockAt(String instant) {
    return Clock.fixed(Instant.parse(instant), ZoneOffset.UTC);
  }

  @Test
  void spentThisMonthFollowsTheClock() {
    assertEquals(kronor(500), budget.getSpentThisMonth(FOOD));
    assertEquals(
        kronor(999), new Budget(ledger, clockAt("2026-11-15T12:00:00Z")).getSpentThisMonth(FOOD));
  }

  @Test
  void exampleScenarioFromTheIssue() {
    BudgetLimit limit = budget.getLimits().get(0);
    Amount spent = budget.getSpent(FOOD, DECEMBER);

    assertEquals(kronor(500), spent);
    assertEquals(kronor(500), limit.remaining(spent));
    assertFalse(limit.isReached(spent));
  }

  @Test
  void addsAndRemovesLimits() {
    budget.addLimit(BudgetLimit.of(TRANSPORT, kronor(50)));
    assertEquals(2, budget.getLimits().size());

    budget.removeLimit(FOOD);

    assertEquals(List.of(BudgetLimit.of(TRANSPORT, kronor(50))), budget.getLimits());
  }

  @Test
  void addingALimitForTheSameCategoryReplacesIt() {
    budget.addLimit(BudgetLimit.of(Category.of("food"), kronor(400)));

    assertEquals(List.of(BudgetLimit.of(FOOD, kronor(400))), budget.getLimits());
  }

  @Test
  void spendingExcludesIncomeOtherCategoriesAndOtherMonths() {
    assertEquals(kronor(500), budget.getSpent(FOOD, DECEMBER));
    assertEquals(kronor(100), budget.getSpent(TRANSPORT, DECEMBER));
    assertEquals(kronor(999), budget.getSpent(FOOD, YearMonth.of(2026, 11)));
  }

  @Test
  void editingATransactionUpdatesSpending() {
    ledger.replaceTransaction(withId(2, "2026-12-09", "Food", -800));

    assertEquals(kronor(1000), budget.getSpent(FOOD, DECEMBER));
    assertTrue(budget.getLimits().get(0).isReached(kronor(1000)));
  }

  @Test
  void deletingATransactionUpdatesSpending() {
    ledger.removeTransaction(withId(1, "2026-12-02", "Food", -200));

    assertEquals(kronor(300), budget.getSpent(FOOD, DECEMBER));
  }

  @Test
  void notifiesOnLimitAndTransactionChanges() {
    int[] calls = {0};
    var subscription = budget.onChange(() -> calls[0]++);

    budget.addLimit(BudgetLimit.of(TRANSPORT, kronor(50)));
    ledger.addTransaction(withId(9, "2026-12-10", "Food", -1));
    subscription.unsubscribe();
    budget.removeLimit(TRANSPORT);

    assertEquals(2, calls[0]);
  }

  @Test
  void startsWithStoredLimitsWhereTheLastOneForACategoryWins() {
    var restored =
        new Budget(
            ledger,
            MID_DECEMBER,
            List.of(
                BudgetLimit.of(FOOD, kronor(1000)),
                BudgetLimit.of(TRANSPORT, kronor(400)),
                BudgetLimit.of(Category.of("food"), kronor(1200))));

    assertEquals(
        List.of(BudgetLimit.of(FOOD, kronor(1200)), BudgetLimit.of(TRANSPORT, kronor(400))),
        restored.getLimits());
  }
}
