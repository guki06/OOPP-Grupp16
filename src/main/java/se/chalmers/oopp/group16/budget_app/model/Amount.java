package se.chalmers.oopp.group16.budget_app.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * An exact, immutable SEK amount in signed milliunits (1,000 milliunits = 1 krona). Incomes are
 * positive and expenses negative. Arithmetic returns new amounts and throws {@link
 * ArithmeticException} instead of silently overflowing.
 */
public record Amount(long milliunits) implements Comparable<Amount> {
  public static final Amount ZERO = new Amount(0);

  private static final String ENTRY_PATTERN = "[0-9]+(\\.[0-9]{1,2})?";

  public static Amount fromMilliunits(long milliunits) {
    return new Amount(milliunits);
  }

  public static Amount ofKronor(long kronor) {
    return new Amount(Math.multiplyExact(kronor, 1000L));
  }

  public static Amount ofKronor(BigDecimal kronor) {
    try {
      return new Amount(
          kronor.movePointRight(3).setScale(0, RoundingMode.UNNECESSARY).longValueExact());
    } catch (ArithmeticException ex) {
      throw new IllegalArgumentException("The amount is too large or too precise.", ex);
    }
  }

  /**
   * Parses a positive amount typed by the user, such as {@code 12}, {@code 12.5} or {@code 12,50}.
   *
   * @throws IllegalArgumentException with a message that can be shown to the user
   */
  public static Amount parsePositive(String text) {
    String normalized = text == null ? "" : text.strip().replace(',', '.');
    if (!normalized.matches(ENTRY_PATTERN)) {
      throw new IllegalArgumentException("Enter a positive amount with up to two decimal places.");
    }
    BigDecimal magnitude = new BigDecimal(normalized);
    if (magnitude.signum() == 0) {
      throw new IllegalArgumentException("Enter an amount greater than zero.");
    }
    try {
      return ofKronor(magnitude);
    } catch (IllegalArgumentException ex) {
      throw new IllegalArgumentException("The amount is too large.", ex);
    }
  }

  /** Parses a transaction entry: a positive amount that is negated when it is an expense. */
  public static Amount parseEntry(String text, boolean expense) {
    Amount magnitude = parsePositive(text);
    return expense ? magnitude.negate() : magnitude;
  }

  public Amount add(Amount other) {
    return new Amount(Math.addExact(milliunits, other.milliunits));
  }

  public Amount subtract(Amount other) {
    return new Amount(Math.subtractExact(milliunits, other.milliunits));
  }

  public Amount negate() {
    return new Amount(Math.negateExact(milliunits));
  }

  public Amount abs() {
    return new Amount(Math.absExact(milliunits));
  }

  public boolean isNegative() {
    return milliunits < 0;
  }

  public boolean isPositive() {
    return milliunits > 0;
  }

  public boolean isZero() {
    return milliunits == 0;
  }

  public boolean isGreaterThan(Amount other) {
    return compareTo(other) > 0;
  }

  public boolean isLessThan(Amount other) {
    return compareTo(other) < 0;
  }

  /** How many percent this amount is of {@code whole}, or 0 when {@code whole} is zero. */
  public double percentageOf(Amount whole) {
    if (whole.isZero()) {
      return 0;
    }
    return BigDecimal.valueOf(milliunits)
        .multiply(BigDecimal.valueOf(100))
        .divide(BigDecimal.valueOf(whole.milliunits), 4, RoundingMode.HALF_UP)
        .doubleValue();
  }

  @Override
  public int compareTo(Amount other) {
    return Long.compare(milliunits, other.milliunits);
  }

  /** The signed amount in kronor, e.g. {@code -12.5} for an expense of 12,50 kr. */
  public BigDecimal inKronor() {
    return BigDecimal.valueOf(milliunits, 3);
  }

  public BigDecimal magnitudeInKronor() {
    return BigDecimal.valueOf(milliunits, 3).abs().stripTrailingZeros();
  }
}
