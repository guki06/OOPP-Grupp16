package se.chalmers.oopp.group16.budget_app.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.Category;
import se.chalmers.oopp.group16.budget_app.model.budget.Budget;
import se.chalmers.oopp.group16.budget_app.model.savings.SavingsPlan;
import se.chalmers.oopp.group16.budget_app.model.transactions.TransactionLedger;

class BudgetAndSavingsServiceTest {
  @Test
  void budgetServiceParsesInputAndSavesTheLimit() {
    var budget = new Budget(new TransactionLedger());
    var service = new BudgetService(budget);

    service.setLimit(" Food ", "1000,50");

    assertEquals(
        Amount.fromMilliunits(1_000_500),
        budget.getLimit(new Category("food")).orElseThrow().limit());
  }

  @Test
  void budgetServiceRejectsInvalidInputWithoutChangingTheBudget() {
    var budget = new Budget(new TransactionLedger());
    var service = new BudgetService(budget);

    assertThrows(IllegalArgumentException.class, () -> service.setLimit("", "100"));
    assertThrows(IllegalArgumentException.class, () -> service.setLimit("Food", "0"));
    assertThrows(IllegalArgumentException.class, () -> service.setLimit("Food", "abc"));
    assertTrue(budget.getLimits().isEmpty());
  }

  @Test
  void savingsServiceCreatesGoalsAndDeposits() {
    var plan = new SavingsPlan();
    var service = new SavingsService(plan);

    var goal = service.createGoal("Trip", "10000");
    var updated = service.deposit(goal, "2500");

    assertEquals(Amount.ofKronor(2500), updated.savedAmount());
    assertEquals(Amount.ofKronor(2500), plan.getTotalSaved());
  }

  @Test
  void savingsServiceRejectsInvalidInput() {
    var plan = new SavingsPlan();
    var service = new SavingsService(plan);

    assertThrows(IllegalArgumentException.class, () -> service.createGoal("Trip", "-1"));
    assertThrows(IllegalArgumentException.class, () -> service.createGoal(" ", "100"));
    assertTrue(plan.getGoals().isEmpty());
  }
}
