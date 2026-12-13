package se.chalmers.oopp.group16.budget_app.model.budget;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.Category;

class BudgetLimitTest {
  private static final Category FOOD = new Category("Food");
  private static final BudgetLimit FOOD_1000 = new BudgetLimit(FOOD, Amount.ofKronor(1000));

  @Test
  void createsAValidLimit() {
    assertEquals(FOOD, FOOD_1000.category());
    assertEquals(Amount.ofKronor(1000), FOOD_1000.limit());
  }

  @Test
  void rejectsNegativeAndZeroLimits() {
    assertThrows(IllegalArgumentException.class, () -> new BudgetLimit(FOOD, Amount.ofKronor(-1)));
    assertThrows(IllegalArgumentException.class, () -> new BudgetLimit(FOOD, Amount.ZERO));
  }

  @Test
  void calculatesRemainingAndUsage() {
    Amount spent = Amount.ofKronor(500);

    assertEquals(Amount.ofKronor(500), FOOD_1000.remaining(spent));
    assertEquals(50.0, FOOD_1000.usagePercentage(spent), 1e-9);
    assertFalse(FOOD_1000.isExceeded(spent));
    assertFalse(FOOD_1000.isReached(spent));
  }

  @Test
  void spendingExactlyTheLimitIsReachedButNotExceeded() {
    Amount spent = Amount.ofKronor(1000);

    assertTrue(FOOD_1000.isReached(spent));
    assertFalse(FOOD_1000.isExceeded(spent));
    assertEquals(Amount.ZERO, FOOD_1000.remaining(spent));
  }

  @Test
  void oneOreOverTheLimitIsExceeded() {
    Amount spent = Amount.ofKronor(1000).add(Amount.fromMilliunits(10));

    assertTrue(FOOD_1000.isExceeded(spent));
    assertEquals(Amount.fromMilliunits(-10), FOOD_1000.remaining(spent));
  }
}
