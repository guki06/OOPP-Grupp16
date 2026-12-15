package se.chalmers.oopp.group16.budget_app.model.savings;

import java.util.Locale;
import java.util.Objects;
import se.chalmers.oopp.group16.budget_app.model.Amount;

/**
 * A named target amount and how much has been saved towards it. Goals are immutable; a deposit
 * returns a new goal. Saving more than the target is allowed: the goal stays reached, progress is
 * capped at 100% and nothing remains.
 */
public record SavingsGoal(String name, Amount targetAmount, Amount savedAmount) {
  /**
   * @throws IllegalArgumentException if the name is blank, the target is not positive or the saved
   *     amount is negative
   */
  public SavingsGoal {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("Enter a name for the savings goal.");
    }
    name = name.strip();
    Objects.requireNonNull(targetAmount, "targetAmount");
    Objects.requireNonNull(savedAmount, "savedAmount");
    if (!targetAmount.isPositive()) {
      throw new IllegalArgumentException("The savings goal must be greater than 0 kr.");
    }
    if (savedAmount.isNegative()) {
      throw new IllegalArgumentException("The saved amount cannot be negative.");
    }
  }

  /** A new goal with nothing saved yet. */
  public SavingsGoal(String name, Amount targetAmount) {
    this(name, targetAmount, Amount.ZERO);
  }

  /** Returns a copy of this goal with {@code amount} added to the saved amount. */
  public SavingsGoal deposit(Amount amount) {
    Objects.requireNonNull(amount, "amount");
    if (!amount.isPositive()) {
      throw new IllegalArgumentException("A deposit must be greater than 0 kr.");
    }
    return new SavingsGoal(name, targetAmount, savedAmount.add(amount));
  }

  /** Progress towards the target in percent, from 0 to 100. */
  public double getProgressPercentage() {
    return Math.min(100, savedAmount.percentageOf(targetAmount));
  }

  /** What is left to save; zero once the goal is reached. */
  public Amount getRemainingAmount() {
    Amount remaining = targetAmount.subtract(savedAmount);
    return remaining.isNegative() ? Amount.ZERO : remaining;
  }

  /** Whether the saved amount has reached the target. */
  public boolean isReached() {
    return !savedAmount.isLessThan(targetAmount);
  }

  /** The lower-case name used to store the goal, so that "Trip" and "trip" are the same goal. */
  public String nameKey() {
    return nameKey(name);
  }

  /** The key {@link #nameKey()} would give a goal called {@code name}. */
  public static String nameKey(String name) {
    return name.strip().toLowerCase(Locale.ROOT);
  }

  /** Whether {@code other} has the same name, ignoring case. */
  public boolean hasSameName(String other) {
    return other != null && name.equalsIgnoreCase(other.strip());
  }
}
