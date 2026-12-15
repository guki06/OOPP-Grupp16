package se.chalmers.oopp.group16.budget_app.model.budget;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.Category;

class BudgetLimitTest {
  private static final Category FOOD = Category.of("Food");
  private static final BudgetLimit FOOD_1000 =
      BudgetLimit.of(FOOD, Amount.fromMilliunits(1000_000));

  @Test
  void createsAValidLimit() {
    assertEquals(FOOD, FOOD_1000.category());
    assertEquals(Amount.fromMilliunits(1000_000), FOOD_1000.limit());
  }

  @Test
  void rejectsNegativeAndZeroLimits() {
    assertThrows(
        IllegalArgumentException.class, () -> BudgetLimit.of(FOOD, Amount.fromMilliunits(-1_000)));
    assertThrows(IllegalArgumentException.class, () -> BudgetLimit.of(FOOD, Amount.ZERO));
  }

  @Test
  void calculatesRemainingAndUsage() {
    Amount spent = Amount.fromMilliunits(500_000);

    assertEquals(Amount.fromMilliunits(500_000), FOOD_1000.remaining(spent));
    assertFalse(FOOD_1000.isReached(spent));
  }

  @Test
  void spendingExactlyTheLimitIsReached() {
    Amount spent = Amount.fromMilliunits(1000_000);

    assertTrue(FOOD_1000.isReached(spent));
    assertEquals(Amount.ZERO, FOOD_1000.remaining(spent));
  }

  @Test
  void spendingOverTheLimitLeavesANegativeRemainder() {
    Amount spent = Amount.fromMilliunits(1000_000).add(Amount.fromMilliunits(10));

    assertTrue(FOOD_1000.isReached(spent));
    assertEquals(Amount.fromMilliunits(-10), FOOD_1000.remaining(spent));
  }
}
