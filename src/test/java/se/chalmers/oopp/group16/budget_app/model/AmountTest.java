package se.chalmers.oopp.group16.budget_app.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class AmountTest {
  @Test
  void subtractsWithoutLosingPrecision() {
    Amount difference =
        Amount.ofKronor(new BigDecimal("10.50")).subtract(Amount.ofKronor(new BigDecimal("10.49")));

    assertEquals(Amount.ofKronor(new BigDecimal("0.01")), difference);
  }

  @Test
  void addsAndReturnsANewAmount() {
    Amount hundred = Amount.ofKronor(100);

    assertEquals(Amount.ofKronor(150), hundred.add(Amount.ofKronor(50)));
    assertEquals(Amount.ofKronor(100), hundred);
  }

  @Test
  void absoluteValueAndNegation() {
    assertEquals(Amount.ofKronor(150), Amount.ofKronor(-150).abs());
    assertEquals(Amount.ofKronor(-150), Amount.ofKronor(150).negate());
  }

  @Test
  void signChecks() {
    assertTrue(Amount.ofKronor(1).isPositive());
    assertTrue(Amount.ofKronor(-1).isNegative());
    assertTrue(Amount.ZERO.isZero());
    assertFalse(Amount.ZERO.isPositive());
    assertFalse(Amount.ZERO.isNegative());
  }

  @Test
  void comparesByValue() {
    assertTrue(Amount.ofKronor(2).isGreaterThan(Amount.ofKronor(1)));
    assertTrue(Amount.ofKronor(-2).isLessThan(Amount.ofKronor(1)));
    assertEquals(0, Amount.fromMilliunits(1000).compareTo(Amount.ofKronor(1)));
  }

  @Test
  void overflowThrowsInsteadOfWrappingAround() {
    Amount max = Amount.fromMilliunits(Long.MAX_VALUE);
    Amount min = Amount.fromMilliunits(Long.MIN_VALUE);

    assertThrows(ArithmeticException.class, () -> max.add(Amount.fromMilliunits(1)));
    assertThrows(ArithmeticException.class, () -> min.subtract(Amount.fromMilliunits(1)));
    assertThrows(ArithmeticException.class, min::abs);
  }

  @Test
  void parsesPositiveEntriesWithCommaOrDot() {
    assertEquals(Amount.fromMilliunits(12_500), Amount.parsePositive("12,5"));
    assertEquals(Amount.fromMilliunits(12_340), Amount.parsePositive(" 12.34 "));
    assertEquals(Amount.ofKronor(-40), Amount.parseEntry("40", true));
    assertEquals(Amount.ofKronor(40), Amount.parseEntry("40", false));
  }

  @Test
  void rejectsInvalidEntries() {
    for (String text : new String[] {"", " ", "abc", "-5", "0", "0,00", "1.234", null}) {
      assertThrows(IllegalArgumentException.class, () -> Amount.parsePositive(text), text);
    }
    assertThrows(IllegalArgumentException.class, () -> Amount.parsePositive("99999999999999999"));
  }

  @Test
  void percentageOfAWhole() {
    assertEquals(25.0, Amount.ofKronor(2500).percentageOf(Amount.ofKronor(10_000)), 1e-9);
    assertEquals(0.0, Amount.ofKronor(5).percentageOf(Amount.ZERO), 1e-9);
  }
}
