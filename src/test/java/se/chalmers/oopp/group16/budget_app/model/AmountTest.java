package se.chalmers.oopp.group16.budget_app.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class AmountTest {
  @Test
  void subtractsWithoutLosingPrecision() {
    Amount difference = Amount.parsePositive("10.50").subtract(Amount.parsePositive("10.49"));

    assertEquals(Amount.fromMilliunits(10), difference);
  }

  @Test
  void addsAndReturnsANewAmount() {
    Amount hundred = Amount.fromMilliunits(100_000);

    assertEquals(Amount.fromMilliunits(150_000), hundred.add(Amount.fromMilliunits(50_000)));
    assertEquals(Amount.fromMilliunits(100_000), hundred);
  }

  @Test
  void absoluteValueAndNegation() {
    assertEquals(Amount.fromMilliunits(150_000), Amount.fromMilliunits(-150_000).abs());
    assertEquals(Amount.fromMilliunits(-150_000), Amount.fromMilliunits(150_000).negate());
  }

  @Test
  void signChecks() {
    assertTrue(Amount.fromMilliunits(1_000).isPositive());
    assertTrue(Amount.fromMilliunits(-1_000).isNegative());
    assertTrue(Amount.ZERO.isZero());
    assertFalse(Amount.ZERO.isPositive());
    assertFalse(Amount.ZERO.isNegative());
  }

  @Test
  void comparesByValue() {
    assertTrue(Amount.fromMilliunits(-2_000).isLessThan(Amount.fromMilliunits(1_000)));
    assertEquals(0, Amount.fromMilliunits(1000).compareTo(Amount.fromMilliunits(1_000)));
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
    assertEquals(Amount.fromMilliunits(-40_000), Amount.parseEntry("40", true));
    assertEquals(Amount.fromMilliunits(40_000), Amount.parseEntry("40", false));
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
    assertEquals(
        25.0,
        Amount.fromMilliunits(2500_000).percentageOf(Amount.fromMilliunits(10_000_000)),
        1e-9);
    assertEquals(0.0, Amount.fromMilliunits(5_000).percentageOf(Amount.ZERO), 1e-9);
  }
}
