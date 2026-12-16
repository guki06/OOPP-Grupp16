package se.chalmers.oopp.group16.budget_app.view.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import se.chalmers.oopp.group16.budget_app.model.Amount;

public final class MoneyFormatter {
  private MoneyFormatter() {}

  /** Formats an amount in kronor to two decimals, rounding half up, without a currency suffix. */
  public static String format(Amount amount) {
    var symbols = DecimalFormatSymbols.getInstance(Locale.ROOT);
    symbols.setGroupingSeparator(' ');
    symbols.setDecimalSeparator(',');
    var formatter = new DecimalFormat("#,##0.00", symbols);
    return formatter.format(
        BigDecimal.valueOf(amount.milliunits(), 3).setScale(2, RoundingMode.HALF_UP));
  }
}
