package se.chalmers.oopp.group16.budget_app.utils;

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

  /** Parses dates such as "1 Dec 26", with two-digit years interpreted as 2000–2099. */
  public static LocalDate parse(String date) {
    return LocalDate.parse(date, FORMATTER);
  }
}
