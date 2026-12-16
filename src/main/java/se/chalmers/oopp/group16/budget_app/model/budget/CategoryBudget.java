package se.chalmers.oopp.group16.budget_app.model.budget;

import java.util.Comparator;
import java.util.Objects;
import java.util.Optional;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.Category;

/**
 * One category on the budget page: what was spent in it this month and last month, and its limit if
 * it has one.
 */
public record CategoryBudget(
    Category category, Amount spent, Amount spentLastMonth, Optional<BudgetLimit> limit) {

  /** How close the spending is to the limit. */
  public enum Status {
    NO_LIMIT,
    ON_TRACK,
    NEARLY_REACHED,
    REACHED
  }

  /** From this share of the limit, in percent, the limit counts as nearly reached. */
  private static final double NEARLY_REACHED_PERCENT = 80;

  /**
   * Most urgent first: categories with a limit by how much of it is used, then the ones without a
   * limit by spending. Equal rows are ordered by name.
   */
  static final Comparator<CategoryBudget> MOST_URGENT_FIRST =
      Comparator.comparing((CategoryBudget row) -> row.limit().isEmpty())
          .thenComparing(CategoryBudget::percentUsed, Comparator.reverseOrder())
          .thenComparing(CategoryBudget::spent, Comparator.reverseOrder())
          .thenComparing(row -> row.category().matchingKey());

  public CategoryBudget {
    Objects.requireNonNull(category, "category");
    Objects.requireNonNull(spent, "spent");
    Objects.requireNonNull(spentLastMonth, "spentLastMonth");
    Objects.requireNonNull(limit, "limit");
  }

  /** How many percent of the limit is spent, or 0 without a limit. Can be more than 100. */
  public double percentUsed() {
    return limit.map(value -> spent.percentageOf(value.limit())).orElse(0.0);
  }

  /** What is left of the limit; negative when it is exceeded, and empty without a limit. */
  public Optional<Amount> remaining() {
    return limit.map(value -> value.remaining(spent));
  }

  public Status status() {
    if (limit.isEmpty()) {
      return Status.NO_LIMIT;
    }
    if (limit.get().isReached(spent)) {
      return Status.REACHED;
    }
    return percentUsed() >= NEARLY_REACHED_PERCENT ? Status.NEARLY_REACHED : Status.ON_TRACK;
  }
}
