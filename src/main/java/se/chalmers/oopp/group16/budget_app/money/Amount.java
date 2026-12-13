package se.chalmers.oopp.group16.budget_app.money;

import java.math.BigDecimal;

/** An exact SEK amount in signed milliunits (1,000 milliunits = 1 krona). */
public record Amount(long milliunits) {
  public static final Amount ZERO = new Amount(0);

  public static Amount fromMilliunits(long milliunits) {
    return new Amount(milliunits);
  }

  public Amount plus(Amount other) {
    return new Amount(Math.addExact(milliunits, other.milliunits));
  }

  public Amount minus(Amount other) {
    return new Amount(Math.subtractExact(milliunits, other.milliunits));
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

  /** The signed amount in kronor, e.g. {@code -12.5} for an expense of 12,50 kr. */
  public BigDecimal inKronor() {
    return BigDecimal.valueOf(milliunits, 3);
  }

  public BigDecimal magnitudeInKronor() {
    return BigDecimal.valueOf(milliunits, 3).abs().stripTrailingZeros();
  }

  public static Amount parseEntry(String text, boolean expense) {
    String normalized = text.strip().replace(',', '.');
    if (!normalized.matches("[0-9]+(\\.[0-9]{1,2})?")) {
      throw new IllegalArgumentException("Enter a positive amount with up to two decimal places.");
    }
    BigDecimal magnitude = new BigDecimal(normalized);
    if (magnitude.signum() == 0) {
      throw new IllegalArgumentException("Enter an amount greater than zero.");
    }
    try {
      BigDecimal signed = expense ? magnitude.negate() : magnitude;
      return fromMilliunits(signed.movePointRight(3).longValueExact());
    } catch (ArithmeticException ex) {
      throw new IllegalArgumentException("The amount is too large.", ex);
    }
  }
}
