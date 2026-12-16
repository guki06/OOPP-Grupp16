package se.chalmers.oopp.group16.budget_app.view.utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Locale;

public final class DateFormatter {
  private static final DateTimeFormatter FORMATTER =
      DateTimeFormatter.ofPattern("d MMM uu", Locale.ENGLISH)
          .withResolverStyle(ResolverStyle.STRICT);

  private DateFormatter() {}

  public static String format(LocalDate date) {
    return date.format(FORMATTER);
  }
}
