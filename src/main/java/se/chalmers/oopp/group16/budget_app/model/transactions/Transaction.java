package se.chalmers.oopp.group16.budget_app.model.transactions;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Objects;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.Category;

/**
 * One income or expense. Incomes have a positive amount and expenses a negative one.
 *
 * @param category the category, or {@code null} when uncategorized
 * @param account optional free text, or {@code null}
 * @param notes optional free text, or {@code null}
 */
public record Transaction(
    long id, LocalDate date, String account, String notes, Category category, Amount amount) {
  public Transaction {
    Objects.requireNonNull(date, "date");
    Objects.requireNonNull(amount, "amount");
  }

  /** Whether the amount is positive. */
  public boolean isIncome() {
    return amount.isPositive();
  }

  /** Whether the amount is negative. */
  public boolean isExpense() {
    return amount.isNegative();
  }

  /** Whether the transaction is dated in {@code month}. */
  public boolean belongsTo(YearMonth month) {
    return YearMonth.from(date).equals(month);
  }

  /** Whether the transaction is in {@code other}; {@code null} means uncategorized. */
  public boolean hasCategory(Category other) {
    return Objects.equals(category, other);
  }
}
