package se.chalmers.oopp.group16.budget_app.model.budget;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static se.chalmers.oopp.group16.budget_app.model.transactions.TestTransactions.kronor;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import se.chalmers.oopp.group16.budget_app.model.Category;
import se.chalmers.oopp.group16.budget_app.model.budget.CategoryBudget.Status;

class CategoryBudgetTest {
  private static final Category FOOD = Category.of("Food");

  private static CategoryBudget spending(int spent, int limit) {
    return new CategoryBudget(
        FOOD, kronor(spent), kronor(0), Optional.of(BudgetLimit.of(FOOD, kronor(limit))));
  }

  @Test
  void statusFollowsTheShareOfTheLimitThatIsUsed() {
    assertEquals(Status.ON_TRACK, spending(790, 1000).status());
    assertEquals(Status.NEARLY_REACHED, spending(800, 1000).status());
    assertEquals(Status.REACHED, spending(1000, 1000).status());
    assertEquals(Status.REACHED, spending(1200, 1000).status());
  }

  @Test
  void remainingIsNegativeWhenTheLimitIsExceeded() {
    assertEquals(Optional.of(kronor(-200)), spending(1200, 1000).remaining());
    assertEquals(120.0, spending(1200, 1000).percentUsed());
  }

  @Test
  void aCategoryWithoutALimitHasNoStatusOrRemainder() {
    var row = new CategoryBudget(FOOD, kronor(300), kronor(0), Optional.empty());

    assertEquals(Status.NO_LIMIT, row.status());
    assertEquals(Optional.empty(), row.remaining());
    assertEquals(0.0, row.percentUsed());
  }
}
