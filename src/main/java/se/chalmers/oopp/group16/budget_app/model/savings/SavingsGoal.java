package se.chalmers.oopp.group16.budget_app.model.savings;

import java.util.Locale;
import java.util.Objects;
import se.chalmers.oopp.group16.budget_app.model.Amount;

/**
 * A named target amount and how much has been saved towards it. Goals are immutable; a deposit
 * returns a new goal. Saving more than the target is allowed: the goal stays reached, progress is
 * capped at 100% and nothing remains.
 */
public final class SavingsGoal {
  private final String name;
  private final Amount targetAmount;
  private final Amount savedAmount;

  private SavingsGoal(String name, Amount targetAmount, Amount savedAmount) {
    this.name = name;
    this.targetAmount = targetAmount;
    this.savedAmount = savedAmount;
  }

  /**
   * Creates a goal with {@code savedAmount} already saved, for example loaded from the database.
   *
   * @throws IllegalArgumentException if the name is blank, the target is not positive or the saved
   *     amount is negative
   */
  public static SavingsGoal of(String name, Amount targetAmount, Amount savedAmount)
      throws IllegalArgumentException {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("Enter a name for the savings goal.");
    }
    Objects.requireNonNull(targetAmount, "targetAmount");
    Objects.requireNonNull(savedAmount, "savedAmount");
    if (!targetAmount.isPositive()) {
      throw new IllegalArgumentException("The savings goal must be greater than 0 kr.");
    }
    if (savedAmount.isNegative()) {
      throw new IllegalArgumentException("The saved amount cannot be negative.");
    }
    return new SavingsGoal(name.strip(), targetAmount, savedAmount);
  }

  /**
   * Creates a new goal with nothing saved yet.
   *
   * @throws IllegalArgumentException if the name is blank or the target is not positive
   */
  public static SavingsGoal of(String name, Amount targetAmount) throws IllegalArgumentException {
    return of(name, targetAmount, Amount.ZERO);
  }

  public String name() {
    return name;
  }

  public Amount targetAmount() {
    return targetAmount;
  }

  public Amount savedAmount() {
    return savedAmount;
  }

  /**
   * Returns a copy of this goal with {@code amount} added to the saved amount.
   *
   * @throws IllegalArgumentException if the amount is not positive
   */
  public SavingsGoal deposit(Amount amount) throws IllegalArgumentException {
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
    return other != null && nameKey().equals(nameKey(other));
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof SavingsGoal that
        && name.equals(that.name)
        && targetAmount.equals(that.targetAmount)
        && savedAmount.equals(that.savedAmount);
  }

  @Override
  public int hashCode() {
    return Objects.hash(name, targetAmount, savedAmount);
  }

  @Override
  public String toString() {
    return "SavingsGoal[" + name + ", " + savedAmount + " of " + targetAmount + "]";
  }
}
