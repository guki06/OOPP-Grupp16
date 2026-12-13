package se.chalmers.oopp.group16.budget_app.model.budget;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static se.chalmers.oopp.group16.budget_app.model.transactions.TestTransactions.kronor;
import static se.chalmers.oopp.group16.budget_app.model.transactions.TestTransactions.withId;

import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.Category;
import se.chalmers.oopp.group16.budget_app.model.transactions.Transaction;
import se.chalmers.oopp.group16.budget_app.model.transactions.TransactionLedger;

class BudgetTest {
  private static final YearMonth DECEMBER = YearMonth.of(2026, 12);
  private static final Category FOOD = new Category("Food");
  private static final Category TRANSPORT = new Category("Transport");

  private TransactionLedger ledger;
  private Budget budget;

  @BeforeEach
  void setUp() {
    ledger =
        new TransactionLedger(
            List.of(
                withId(1, "2026-12-02", "Food", -200),
                withId(2, "2026-12-09", "Food", -300),
                withId(3, "2026-12-04", "Transport", -100),
                withId(4, "2026-12-01", "Food", 50),
                withId(5, "2026-11-30", "Food", -999)));
    budget = new Budget(ledger);
    budget.addLimit(new BudgetLimit(FOOD, kronor(1000)));
  }

  @Test
  void exampleScenarioFromTheIssue() {
    BudgetLimit limit = budget.getLimit(FOOD).orElseThrow();
    Amount spent = budget.getSpent(FOOD, DECEMBER);

    assertEquals(kronor(500), spent);
    assertEquals(kronor(500), budget.getRemaining(FOOD, DECEMBER).orElseThrow());
    assertEquals(50.0, limit.usagePercentage(spent), 1e-9);
    assertTrue(budget.getExceededLimits(DECEMBER).isEmpty());
  }

  @Test
  void addsAndRemovesLimits() {
    budget.addLimit(new BudgetLimit(TRANSPORT, kronor(50)));
    assertEquals(2, budget.getLimits().size());

    budget.removeLimit(FOOD);

    assertEquals(List.of(new BudgetLimit(TRANSPORT, kronor(50))), budget.getLimits());
  }

  @Test
  void addingALimitForTheSameCategoryReplacesIt() {
    budget.addLimit(new BudgetLimit(new Category("food"), kronor(400)));

    assertEquals(1, budget.getLimits().size());
    assertEquals(kronor(400), budget.getLimit(FOOD).orElseThrow().limit());
    assertEquals(List.of(budget.getLimit(FOOD).orElseThrow()), budget.getExceededLimits(DECEMBER));
  }

  @Test
  void spendingExcludesIncomeOtherCategoriesAndOtherMonths() {
    assertEquals(kronor(500), budget.getSpent(FOOD, DECEMBER));
    assertEquals(kronor(100), budget.getSpent(TRANSPORT, DECEMBER));
    assertEquals(kronor(999), budget.getSpent(FOOD, YearMonth.of(2026, 11)));
  }

  @Test
  void categoryWithoutLimitHasNoRemaining() {
    assertTrue(budget.getRemaining(TRANSPORT, DECEMBER).isEmpty());
  }

  @Test
  void editingATransactionUpdatesSpending() {
    ledger.replaceTransaction(withId(2, "2026-12-09", "Food", -800));

    assertEquals(kronor(1000), budget.getSpent(FOOD, DECEMBER));
    assertEquals(Amount.ZERO, budget.getRemaining(FOOD, DECEMBER).orElseThrow());
  }

  @Test
  void deletingATransactionUpdatesSpending() {
    Transaction food = ledger.findById(1).orElseThrow();

    ledger.removeTransaction(food);

    assertEquals(kronor(300), budget.getSpent(FOOD, DECEMBER));
  }

  @Test
  void notifiesOnLimitAndTransactionChanges() {
    int[] calls = {0};
    var subscription = budget.onChange(() -> calls[0]++);

    budget.addLimit(new BudgetLimit(TRANSPORT, kronor(50)));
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
            List.of(
                new BudgetLimit(FOOD, kronor(1000)),
                new BudgetLimit(TRANSPORT, kronor(400)),
                new BudgetLimit(new Category("food"), kronor(1200))));

    assertEquals(
        List.of(new BudgetLimit(FOOD, kronor(1200)), new BudgetLimit(TRANSPORT, kronor(400))),
        restored.getLimits());
  }
}
