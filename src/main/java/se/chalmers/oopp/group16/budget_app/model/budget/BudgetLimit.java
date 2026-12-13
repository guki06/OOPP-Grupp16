package se.chalmers.oopp.group16.budget_app.model.budget;

import java.util.Objects;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.Category;

/** A monthly spending limit for one category. */
public record BudgetLimit(Category category, Amount limit) {
  /**
   * @throws IllegalArgumentException if the limit is not greater than zero
   */
  public BudgetLimit {
    Objects.requireNonNull(category, "category");
    Objects.requireNonNull(limit, "limit");
    if (!limit.isPositive()) {
      throw new IllegalArgumentException("A limit must be greater than 0 kr.");
    }
  }

  /** What is left of the limit after {@code spent}; negative when the limit is exceeded. */
  public Amount remaining(Amount spent) {
    return limit.subtract(spent);
  }

  /** Whether {@code spent} has used up the whole limit. */
  public boolean isReached(Amount spent) {
    return !spent.isLessThan(limit);
  }

  /** Whether {@code spent} is more than the limit. */
  public boolean isExceeded(Amount spent) {
    return spent.isGreaterThan(limit);
  }

  /** How much of the limit {@code spent} uses, in percent; can be over 100. */
  public double usagePercentage(Amount spent) {
    return spent.percentageOf(limit);
  }
}
