package se.chalmers.oopp.group16.budget_app.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * An exact, immutable SEK amount in signed milliunits (1,000 milliunits = 1 krona). Incomes are
 * positive and expenses negative. Arithmetic returns new amounts and throws {@link
 * ArithmeticException} instead of silently overflowing.
 */
public record Amount(long milliunits) implements Comparable<Amount> {
  /** Zero kronor. */
  public static final Amount ZERO = new Amount(0);

  private static final String ENTRY_PATTERN = "[0-9]+(\\.[0-9]{1,2})?";

  /** Creates an amount from signed milliunits, as stored in the database. */
  public static Amount fromMilliunits(long milliunits) {
    return new Amount(milliunits);
  }

  /**
   * Creates an amount from kronor with at most three decimals.
   *
   * @throws IllegalArgumentException if the value is too large or has more than three decimals
   */
  private static Amount ofKronor(BigDecimal kronor) throws IllegalArgumentException {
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
  public static Amount parsePositive(String text) throws IllegalArgumentException {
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

  /**
   * Parses a transaction entry: a positive amount that is negated when it is an expense.
   *
   * @throws IllegalArgumentException with a message that can be shown to the user
   */
  public static Amount parseEntry(String text, boolean expense) throws IllegalArgumentException {
    Amount magnitude = parsePositive(text);
    return expense ? magnitude.negate() : magnitude;
  }

  /**
   * Returns this amount plus {@code other}.
   *
   * @throws ArithmeticException if the result does not fit in a {@code long} of milliunits
   */
  public Amount add(Amount other) throws ArithmeticException {
    return new Amount(Math.addExact(milliunits, other.milliunits));
  }

  /**
   * Returns this amount minus {@code other}.
   *
   * @throws ArithmeticException if the result does not fit in a {@code long} of milliunits
   */
  public Amount subtract(Amount other) throws ArithmeticException {
    return new Amount(Math.subtractExact(milliunits, other.milliunits));
  }

  /**
   * Returns the amount with the opposite sign, turning an income into an expense and back.
   *
   * @throws ArithmeticException if the result does not fit in a {@code long} of milliunits
   */
  public Amount negate() throws ArithmeticException {
    return new Amount(Math.negateExact(milliunits));
  }

  /**
   * Returns the amount without its sign.
   *
   * @throws ArithmeticException if the result does not fit in a {@code long} of milliunits
   */
  public Amount abs() throws ArithmeticException {
    return new Amount(Math.absExact(milliunits));
  }

  /** Whether this is less than zero, as for an expense. */
  public boolean isNegative() {
    return milliunits < 0;
  }

  /** Whether this is more than zero, as for an income. */
  public boolean isPositive() {
    return milliunits > 0;
  }

  public boolean isZero() {
    return milliunits == 0;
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

  /** The amount without its sign, in kronor and without trailing zeros, e.g. {@code 12.5}. */
  public BigDecimal magnitudeInKronor() {
    return BigDecimal.valueOf(milliunits, 3).abs().stripTrailingZeros();
  }
}
