package se.chalmers.oopp.group16.budget_app.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public final class MoneyFormatter {
  private MoneyFormatter() {}

  /**
   * Formats milliunits (1,000 = 1 currency unit) to two decimals, rounding half up, without a
   * currency suffix.
   */
  public static String format(long milliunits) {
    var symbols = DecimalFormatSymbols.getInstance(Locale.ROOT);
    symbols.setGroupingSeparator(' ');
    symbols.setDecimalSeparator(',');
    var formatter = new DecimalFormat("#,##0.00", symbols);
    return formatter.format(BigDecimal.valueOf(milliunits, 3).setScale(2, RoundingMode.HALF_UP));
  }
}
