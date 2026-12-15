package se.chalmers.oopp.group16.budget_app.model.savings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import se.chalmers.oopp.group16.budget_app.model.Amount;

class SavingsGoalTest {
  private static final Amount TEN_THOUSAND = Amount.fromMilliunits(10_000_000);

  @Test
  void createsAValidGoal() {
    var goal = SavingsGoal.of("  Trip  ", TEN_THOUSAND);

    assertEquals("Trip", goal.name());
    assertEquals(Amount.ZERO, goal.savedAmount());
  }

  @Test
  void rejectsInvalidGoals() {
    assertThrows(IllegalArgumentException.class, () -> SavingsGoal.of(" ", TEN_THOUSAND));
    assertThrows(IllegalArgumentException.class, () -> SavingsGoal.of(null, TEN_THOUSAND));
    assertThrows(
        IllegalArgumentException.class,
        () -> SavingsGoal.of("Trip", Amount.fromMilliunits(-1_000)));
    assertThrows(IllegalArgumentException.class, () -> SavingsGoal.of("Trip", Amount.ZERO));
    assertThrows(
        IllegalArgumentException.class,
        () -> SavingsGoal.of("Trip", TEN_THOUSAND, Amount.fromMilliunits(-1_000)));
  }

  @Test
  void rejectsInvalidDeposits() {
    var goal = SavingsGoal.of("Trip", TEN_THOUSAND);

    assertThrows(IllegalArgumentException.class, () -> goal.deposit(Amount.ZERO));
    assertThrows(IllegalArgumentException.class, () -> goal.deposit(Amount.fromMilliunits(-5_000)));
    assertEquals(Amount.ZERO, goal.savedAmount());
  }

  @Test
  void exampleScenarioFromTheIssue() {
    var goal = SavingsGoal.of("Trip", TEN_THOUSAND, Amount.fromMilliunits(2500_000));

    assertEquals(25.0, goal.getProgressPercentage(), 1e-9);
    assertEquals(Amount.fromMilliunits(7500_000), goal.getRemainingAmount());
    assertFalse(goal.isReached());

    var completed = goal.deposit(Amount.fromMilliunits(7500_000));

    assertEquals(100.0, completed.getProgressPercentage(), 1e-9);
    assertEquals(Amount.ZERO, completed.getRemainingAmount());
    assertTrue(completed.isReached());
    assertEquals(Amount.fromMilliunits(2500_000), goal.savedAmount(), "deposit returns a new goal");
  }

  @Test
  void savingMoreThanTheTargetCapsProgressAndRemaining() {
    var goal = SavingsGoal.of("Trip", TEN_THOUSAND).deposit(Amount.fromMilliunits(12_000_000));

    assertEquals(Amount.fromMilliunits(12_000_000), goal.savedAmount());
    assertEquals(100.0, goal.getProgressPercentage(), 1e-9);
    assertEquals(Amount.ZERO, goal.getRemainingAmount());
    assertTrue(goal.isReached());
  }
}
