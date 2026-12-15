package se.chalmers.oopp.group16.budget_app.model.budget;

import java.util.Objects;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.Category;

/** A monthly spending limit for one category. Immutable. */
public final class BudgetLimit {
  private final Category category;
  private final Amount limit;

  private BudgetLimit(Category category, Amount limit) {
    this.category = category;
    this.limit = limit;
  }

  /**
   * Creates a limit of {@code limit} for {@code category}.
   *
   * @throws IllegalArgumentException if the limit is not greater than zero
   */
  public static BudgetLimit of(Category category, Amount limit) throws IllegalArgumentException {
    Objects.requireNonNull(category, "category");
    Objects.requireNonNull(limit, "limit");
    if (!limit.isPositive()) {
      throw new IllegalArgumentException("A limit must be greater than 0 kr.");
    }
    return new BudgetLimit(category, limit);
  }

  public Category category() {
    return category;
  }

  public Amount limit() {
    return limit;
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

  @Override
  public boolean equals(Object other) {
    return other instanceof BudgetLimit that
        && category.equals(that.category)
        && limit.equals(that.limit);
  }

  @Override
  public int hashCode() {
    return Objects.hash(category, limit);
  }

  @Override
  public String toString() {
    return "BudgetLimit[" + category + ", " + limit + "]";
  }
}
