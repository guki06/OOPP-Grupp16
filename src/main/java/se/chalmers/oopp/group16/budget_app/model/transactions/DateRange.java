package se.chalmers.oopp.group16.budget_app.model.transactions;

import java.time.LocalDate;

public enum DateRange {
  ALL,
  TODAY,
  YESTERDAY,
  LAST_7_DAYS,
  LAST_30_DAYS,
  THIS_MONTH;

  public boolean includes(LocalDate date, LocalDate today) {
    LocalDate start =
        switch (this) {
          case ALL -> LocalDate.MIN;
          case TODAY -> today;
          case YESTERDAY -> today.minusDays(1);
          case LAST_7_DAYS -> today.minusDays(6);
          case LAST_30_DAYS -> today.minusDays(29);
          case THIS_MONTH -> today.withDayOfMonth(1);
        };
    LocalDate end =
        switch (this) {
          case ALL -> LocalDate.MAX;
          case YESTERDAY -> today.minusDays(1);
          default -> today;
        };
    return !date.isBefore(start) && !date.isAfter(end);
  }
}
