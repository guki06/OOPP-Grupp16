package se.chalmers.oopp.group16.budget_app.money;

import java.math.BigDecimal;

/** An exact SEK amount in signed milliunits (1,000 milliunits = 1 krona). */
public record Amount(long milliunits) {
  public static Amount fromMilliunits(long milliunits) {
    return new Amount(milliunits);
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
