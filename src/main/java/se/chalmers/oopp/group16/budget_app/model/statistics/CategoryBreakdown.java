package se.chalmers.oopp.group16.budget_app.model.statistics;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.Category;
import se.chalmers.oopp.group16.budget_app.model.transactions.Transaction;

/** How a collection of expenses is distributed over categories. Incomes are ignored. */
public final class CategoryBreakdown {
  /** Shown for expenses that have no category. */
  public static final String UNCATEGORIZED = "Uncategorized";

  /**
   * The spending in one category.
   *
   * @param category the category, or {@code null} for uncategorized expenses
   * @param spent the total spent, as a positive amount
   * @param percentage the share of all spending, from 0 to 100
   */
  public record CategoryTotal(Category category, Amount spent, double percentage) {
    /** Whether this total is for expenses without a category. */
    public boolean isUncategorized() {
      return category == null;
    }

    /** The category name, or {@link #UNCATEGORIZED}. */
    public String name() {
      return category == null ? UNCATEGORIZED : category.name();
    }
  }

  private static final Comparator<CategoryTotal> LARGEST_FIRST =
      Comparator.comparingLong((CategoryTotal total) -> total.spent().milliunits())
          .reversed()
          .thenComparing(CategoryTotal::isUncategorized)
          .thenComparing(total -> total.name().toLowerCase(Locale.ROOT));

  private final List<CategoryTotal> totals;
  private final Amount totalSpent;

  /** Sums the expenses in {@code transactions} per category. */
  public CategoryBreakdown(Collection<Transaction> transactions) {
    Map<Category, Amount> spentByCategory = new LinkedHashMap<>();
    Amount total = Amount.ZERO;
    for (Transaction transaction : transactions) {
      if (transaction.amount().isNegative()) {
        Amount spent = transaction.amount().abs();
        spentByCategory.merge(transaction.category(), spent, Amount::add);
        total = total.add(spent);
      }
    }
    this.totalSpent = total;

    var result = new ArrayList<CategoryTotal>();
    spentByCategory.forEach(
        (category, spent) ->
            result.add(new CategoryTotal(category, spent, spent.percentageOf(totalSpent))));
    result.sort(LARGEST_FIRST);
    this.totals = List.copyOf(result);
  }

  /** The spending per category, largest first. Ties are ordered by category name. */
  public List<CategoryTotal> totals() {
    return totals;
  }

  /** The total spent over all categories, as a positive amount. */
  public Amount totalSpent() {
    return totalSpent;
  }

  /** The category with the most spending. Ties go to the category name first in order. */
  public Optional<CategoryTotal> largest() {
    return totals.stream().findFirst();
  }

  /** The amount spent in {@code category}, or zero; {@code null} means uncategorized. */
  public Amount spentOn(Category category) {
    return totals.stream()
        .filter(total -> Objects.equals(total.category(), category))
        .map(CategoryTotal::spent)
        .findFirst()
        .orElse(Amount.ZERO);
  }

  /** The share of all spending in {@code category}, from 0 to 100. */
  public double percentageOf(Category category) {
    return spentOn(category).percentageOf(totalSpent);
  }

  /** Whether there were no expenses. */
  public boolean isEmpty() {
    return totals.isEmpty();
  }
}
