package se.chalmers.oopp.group16.budget_app.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class MoneyFormatterTest {
  @Test
  void formatsWholeUnitsWithSpaceSeparatedThousands() {
    assertEquals("0,00", MoneyFormatter.format(0));
    assertEquals("3 200,00", MoneyFormatter.format(3_200_000));
    assertEquals("-146,00", MoneyFormatter.format(-146_000));
  }

  @Test
  void alwaysShowsTwoDecimalsAndRoundsHalfUp() {
    assertEquals("0,00", MoneyFormatter.format(1));
    assertEquals("0,00", MoneyFormatter.format(-1));
    assertEquals("1,01", MoneyFormatter.format(1_010));
    assertEquals("1,10", MoneyFormatter.format(1_100));
    assertEquals("1,23", MoneyFormatter.format(1_234));
    assertEquals("1,24", MoneyFormatter.format(1_235));
    assertEquals("-1,24", MoneyFormatter.format(-1_235));
    assertEquals("1 234,57", MoneyFormatter.format(1_234_567));
    assertEquals("1 000,00", MoneyFormatter.format(999_995));
  }
}
