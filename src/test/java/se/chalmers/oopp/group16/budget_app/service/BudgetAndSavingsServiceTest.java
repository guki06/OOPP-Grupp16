package se.chalmers.oopp.group16.budget_app.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.Category;
import se.chalmers.oopp.group16.budget_app.model.budget.Budget;
import se.chalmers.oopp.group16.budget_app.model.budget.BudgetLimit;
import se.chalmers.oopp.group16.budget_app.model.savings.SavingsGoal;
import se.chalmers.oopp.group16.budget_app.model.savings.SavingsPlan;
import se.chalmers.oopp.group16.budget_app.model.transactions.TransactionLedger;
import se.chalmers.oopp.group16.budget_app.repository.BudgetLimitRepository;
import se.chalmers.oopp.group16.budget_app.repository.PersistenceException;
import se.chalmers.oopp.group16.budget_app.repository.SavingsGoalRepository;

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
      saved.add(new BudgetLimit(category, limit));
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
      saved.add(new SavingsGoal(name, targetAmount, savedAmount));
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

  private final Budget budget = new Budget(new TransactionLedger());
  private final FakeLimitRepository limitRepository = new FakeLimitRepository();
  private final BudgetService budgetService = new BudgetService(budget, limitRepository);

  private final SavingsPlan plan = new SavingsPlan();
  private final FakeGoalRepository goalRepository = new FakeGoalRepository();
  private final SavingsService savingsService = new SavingsService(plan, goalRepository);

  @Test
  void budgetServiceParsesInputAndSavesTheLimit() throws PersistenceException {
    budgetService.setLimit(" Food ", "1000,50");

    var expected = new BudgetLimit(new Category("food"), Amount.fromMilliunits(1_000_500));
    assertEquals(List.of(expected), budget.getLimits());
    assertEquals(List.of(expected), limitRepository.saved);
  }

  @Test
  void budgetServiceRejectsInvalidInputWithoutChangingTheBudget() {
    assertThrows(IllegalArgumentException.class, () -> budgetService.setLimit("", "100"));
    assertThrows(IllegalArgumentException.class, () -> budgetService.setLimit("Food", "0"));
    assertThrows(IllegalArgumentException.class, () -> budgetService.setLimit("Food", "abc"));
    assertTrue(budget.getLimits().isEmpty());
    assertTrue(limitRepository.saved.isEmpty());
  }

  @Test
  void budgetIsUnchangedWhenSavingTheLimitFails() {
    limitRepository.failing = true;

    assertThrows(PersistenceException.class, () -> budgetService.setLimit("Food", "100"));
    assertTrue(budget.getLimits().isEmpty());
  }

  @Test
  void removingALimitRemovesItFromModelAndRepository() throws PersistenceException {
    budgetService.setLimit("Food", "100");

    budgetService.removeLimit(new Category("food"));

    assertTrue(budget.getLimits().isEmpty());
    assertTrue(limitRepository.saved.isEmpty());
  }

  @Test
  void savingsServiceCreatesGoalsAndDeposits() throws PersistenceException {
    var goal = savingsService.createGoal("Trip", "10000");
    var updated = savingsService.deposit(goal, "2500");

    assertEquals(Amount.ofKronor(2500), updated.savedAmount());
    assertEquals(Amount.ofKronor(2500), plan.getTotalSaved());
    assertEquals(List.of(updated), goalRepository.saved);
  }

  @Test
  void savingsServiceRejectsInvalidInput() {
    assertThrows(IllegalArgumentException.class, () -> savingsService.createGoal("Trip", "-1"));
    assertThrows(IllegalArgumentException.class, () -> savingsService.createGoal(" ", "100"));
    assertTrue(plan.getGoals().isEmpty());
    assertTrue(goalRepository.saved.isEmpty());
  }

  @Test
  void duplicateGoalIsRejectedBeforeAnythingIsSaved() throws PersistenceException {
    var trip = savingsService.createGoal("Trip", "10000");
    savingsService.deposit(trip, "100");

    assertThrows(IllegalArgumentException.class, () -> savingsService.createGoal("trip", "50"));
    assertEquals(Amount.ofKronor(100), goalRepository.saved.get(0).savedAmount());
  }

  @Test
  void planIsUnchangedWhenSavingADepositFails() throws PersistenceException {
    var goal = savingsService.createGoal("Trip", "10000");
    goalRepository.failing = true;

    assertThrows(PersistenceException.class, () -> savingsService.deposit(goal, "500"));
    assertEquals(List.of(goal), plan.getGoals());
  }

  @Test
  void removingAGoalRemovesItFromModelAndRepository() throws PersistenceException {
    var goal = savingsService.createGoal("Trip", "10000");

    savingsService.removeGoal(goal);

    assertTrue(plan.getGoals().isEmpty());
    assertTrue(goalRepository.saved.isEmpty());
  }
}
