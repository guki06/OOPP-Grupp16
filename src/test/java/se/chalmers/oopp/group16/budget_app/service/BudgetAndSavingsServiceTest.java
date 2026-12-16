package se.chalmers.oopp.group16.budget_app.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.Category;
import se.chalmers.oopp.group16.budget_app.model.budget.Budget;
import se.chalmers.oopp.group16.budget_app.model.budget.BudgetLimit;
import se.chalmers.oopp.group16.budget_app.model.savings.SavingsGoal;
import se.chalmers.oopp.group16.budget_app.model.savings.SavingsPlan;
import se.chalmers.oopp.group16.budget_app.model.transactions.TestTransactions;
import se.chalmers.oopp.group16.budget_app.model.transactions.Transaction;
import se.chalmers.oopp.group16.budget_app.model.transactions.TransactionLedger;
import se.chalmers.oopp.group16.budget_app.repository.BudgetLimitRepository;
import se.chalmers.oopp.group16.budget_app.repository.PersistenceException;
import se.chalmers.oopp.group16.budget_app.repository.SavingsGoalRepository;
import se.chalmers.oopp.group16.budget_app.repository.TransactionRepository;
import se.chalmers.oopp.group16.budget_app.repository.TransactionRepository.TransactionDraft;

class BudgetAndSavingsServiceTest {
  /** Keeps limits in memory and can be told to fail, to test that the model stays unchanged. */
  private static class FakeLimitRepository implements BudgetLimitRepository {
    final List<BudgetLimit> saved = new ArrayList<>();
    boolean failing;

    @Override
    public List<BudgetLimit> findAll() {
      return List.copyOf(saved);
    }

    @Override
    public void insertOrUpdate(Category category, Amount limit) throws PersistenceException {
      failIfAsked();
      saved.removeIf(existing -> existing.category().equals(category));
      saved.add(BudgetLimit.of(category, limit));
    }

    @Override
    public void deleteByKey(String nameKey) throws PersistenceException {
      failIfAsked();
      saved.removeIf(existing -> existing.category().matchingKey().equals(nameKey));
    }

    private void failIfAsked() throws PersistenceException {
      if (failing) {
        throw new PersistenceException("disk full");
      }
    }
  }

  /** Keeps goals in memory and can be told to fail. */
  private static class FakeGoalRepository implements SavingsGoalRepository {
    final List<SavingsGoal> saved = new ArrayList<>();
    boolean failing;

    @Override
    public List<SavingsGoal> findAll() {
      return List.copyOf(saved);
    }

    @Override
    public void insertOrUpdate(String name, Amount targetAmount, Amount savedAmount)
        throws PersistenceException {
      failIfAsked();
      saved.removeIf(existing -> existing.hasSameName(name));
      saved.add(SavingsGoal.of(name, targetAmount, savedAmount));
    }

    @Override
    public void deleteByKey(String nameKey) throws PersistenceException {
      failIfAsked();
      saved.removeIf(existing -> existing.nameKey().equals(nameKey));
    }

    private void failIfAsked() throws PersistenceException {
      if (failing) {
        throw new PersistenceException("disk full");
      }
    }
  }

  private final Budget budget = new Budget(TransactionLedger.empty(), Clock.systemUTC());
  private final FakeLimitRepository limitRepository = new FakeLimitRepository();
  private final List<Transaction> storedTransactions = new ArrayList<>();
  private final BudgetService budgetService =
      new BudgetService(limitRepository, new StoredTransactions(), Clock.systemUTC());

  private final SavingsPlan plan = SavingsPlan.empty();
  private final FakeGoalRepository goalRepository = new FakeGoalRepository();
  private final SavingsService savingsService = new SavingsService(goalRepository);

  /** Only reads; the budget and savings services never write transactions. */
  private final class StoredTransactions implements TransactionRepository {
    @Override
    public List<Transaction> findAll() {
      return List.copyOf(storedTransactions);
    }

    @Override
    public Transaction create(TransactionDraft draft) {
      throw new UnsupportedOperationException();
    }

    @Override
    public Transaction edit(long id, TransactionDraft draft) {
      throw new UnsupportedOperationException();
    }

    @Override
    public void delete(long id) {
      throw new UnsupportedOperationException();
    }
  }

  @Test
  void budgetServiceLoadsStoredLimitsAndTheSpendingAgainstThem() throws PersistenceException {
    limitRepository.saved.add(BudgetLimit.of(Category.of("Food"), Amount.fromMilliunits(1000_000)));
    storedTransactions.add(TestTransactions.withId(1, "2026-12-03", "Food", -250));

    Budget loaded = budgetService.loadBudget();

    assertEquals(limitRepository.saved, loaded.getLimits());
    assertEquals(
        Amount.fromMilliunits(250_000),
        loaded.getSpent(Category.of("food"), YearMonth.of(2026, 12)));
  }

  @Test
  void savingsServiceLoadsStoredGoals() throws PersistenceException {
    goalRepository.saved.add(SavingsGoal.of("Trip", Amount.fromMilliunits(5000_000)));

    assertEquals(goalRepository.saved, savingsService.loadPlan().getGoals());
  }

  @Test
  void budgetServiceParsesInputAndSavesTheLimit() throws PersistenceException {
    budgetService.setLimit(budget, Category.of("Food"), "1000,50");

    var expected = BudgetLimit.of(Category.of("food"), Amount.fromMilliunits(1_000_500));
    assertEquals(List.of(expected), budget.getLimits());
    assertEquals(List.of(expected), limitRepository.saved);
  }

  @Test
  void budgetServiceRejectsInvalidInputWithoutChangingTheBudget() {
    assertThrows(
        IllegalArgumentException.class,
        () -> budgetService.setLimit(budget, Category.of("Food"), "0"));
    assertThrows(
        IllegalArgumentException.class,
        () -> budgetService.setLimit(budget, Category.of("Food"), "abc"));
    assertTrue(budget.getLimits().isEmpty());
    assertTrue(limitRepository.saved.isEmpty());
  }

  @Test
  void budgetIsUnchangedWhenSavingTheLimitFails() {
    limitRepository.failing = true;

    assertThrows(
        PersistenceException.class,
        () -> budgetService.setLimit(budget, Category.of("Food"), "100"));
    assertTrue(budget.getLimits().isEmpty());
  }

  @Test
  void removingALimitRemovesItFromModelAndRepository() throws PersistenceException {
    budgetService.setLimit(budget, Category.of("Food"), "100");

    budgetService.removeLimit(budget, Category.of("food"));

    assertTrue(budget.getLimits().isEmpty());
    assertTrue(limitRepository.saved.isEmpty());
  }

  @Test
  void savingsServiceCreatesGoalsAndDeposits() throws PersistenceException {
    var goal = savingsService.createGoal(plan, "Trip", "10000");
    var updated = savingsService.deposit(plan, goal, "2500");

    assertEquals(Amount.fromMilliunits(2500_000), updated.savedAmount());
    assertEquals(List.of(updated), plan.getGoals());
    assertEquals(List.of(updated), goalRepository.saved);
  }

  @Test
  void savingsServiceRejectsInvalidInput() {
    assertThrows(
        IllegalArgumentException.class, () -> savingsService.createGoal(plan, "Trip", "-1"));
    assertThrows(IllegalArgumentException.class, () -> savingsService.createGoal(plan, " ", "100"));
    assertTrue(plan.getGoals().isEmpty());
    assertTrue(goalRepository.saved.isEmpty());
  }

  @Test
  void duplicateGoalIsRejectedBeforeAnythingIsSaved() throws PersistenceException {
    var trip = savingsService.createGoal(plan, "Trip", "10000");
    savingsService.deposit(plan, trip, "100");

    assertThrows(
        IllegalArgumentException.class, () -> savingsService.createGoal(plan, "trip", "50"));
    assertEquals(Amount.fromMilliunits(100_000), goalRepository.saved.get(0).savedAmount());
  }

  @Test
  void planIsUnchangedWhenSavingADepositFails() throws PersistenceException {
    var goal = savingsService.createGoal(plan, "Trip", "10000");
    goalRepository.failing = true;

    assertThrows(PersistenceException.class, () -> savingsService.deposit(plan, goal, "500"));
    assertEquals(List.of(goal), plan.getGoals());
  }

  @Test
  void removingAGoalRemovesItFromModelAndRepository() throws PersistenceException {
    var goal = savingsService.createGoal(plan, "Trip", "10000");

    savingsService.removeGoal(plan, goal);

    assertTrue(plan.getGoals().isEmpty());
    assertTrue(goalRepository.saved.isEmpty());
  }
}
