package se.chalmers.oopp.group16.budget_app.model.savings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import se.chalmers.oopp.group16.budget_app.model.Amount;

class SavingsGoalTest {
  private static final Amount TEN_THOUSAND = Amount.ofKronor(10_000);

  @Test
  void createsAValidGoal() {
    var goal = new SavingsGoal("  Trip  ", TEN_THOUSAND);

    assertEquals("Trip", goal.name());
    assertEquals(Amount.ZERO, goal.savedAmount());
  }

  @Test
  void rejectsInvalidGoals() {
    assertThrows(IllegalArgumentException.class, () -> new SavingsGoal(" ", TEN_THOUSAND));
    assertThrows(IllegalArgumentException.class, () -> new SavingsGoal(null, TEN_THOUSAND));
    assertThrows(
        IllegalArgumentException.class, () -> new SavingsGoal("Trip", Amount.ofKronor(-1)));
    assertThrows(IllegalArgumentException.class, () -> new SavingsGoal("Trip", Amount.ZERO));
    assertThrows(
        IllegalArgumentException.class,
        () -> new SavingsGoal("Trip", TEN_THOUSAND, Amount.ofKronor(-1)));
  }

  @Test
  void rejectsInvalidDeposits() {
    var goal = new SavingsGoal("Trip", TEN_THOUSAND);

    assertThrows(IllegalArgumentException.class, () -> goal.deposit(Amount.ZERO));
    assertThrows(IllegalArgumentException.class, () -> goal.deposit(Amount.ofKronor(-5)));
    assertEquals(Amount.ZERO, goal.savedAmount());
  }

  @Test
  void exampleScenarioFromTheIssue() {
    var goal = new SavingsGoal("Trip", TEN_THOUSAND, Amount.ofKronor(2500));

    assertEquals(25.0, goal.getProgressPercentage(), 1e-9);
    assertEquals(Amount.ofKronor(7500), goal.getRemainingAmount());
    assertFalse(goal.isReached());

    var completed = goal.deposit(Amount.ofKronor(7500));

    assertEquals(100.0, completed.getProgressPercentage(), 1e-9);
    assertEquals(Amount.ZERO, completed.getRemainingAmount());
    assertTrue(completed.isReached());
    assertEquals(Amount.ofKronor(2500), goal.savedAmount(), "deposit returns a new goal");
  }

  @Test
  void savingMoreThanTheTargetCapsProgressAndRemaining() {
    var goal = new SavingsGoal("Trip", TEN_THOUSAND).deposit(Amount.ofKronor(12_000));

    assertEquals(Amount.ofKronor(12_000), goal.savedAmount());
    assertEquals(100.0, goal.getProgressPercentage(), 1e-9);
    assertEquals(Amount.ZERO, goal.getRemainingAmount());
    assertTrue(goal.isReached());
  }
}
