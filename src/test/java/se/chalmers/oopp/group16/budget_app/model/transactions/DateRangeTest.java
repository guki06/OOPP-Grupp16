package se.chalmers.oopp.group16.budget_app.model.transactions;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class DateRangeTest {
  private static final LocalDate TODAY = LocalDate.of(2026, 3, 1);

  @Test
  void todayAndYesterday() {
    assertTrue(DateRange.TODAY.includes(TODAY, TODAY));
    assertFalse(DateRange.TODAY.includes(TODAY.minusDays(1), TODAY));
    assertTrue(DateRange.YESTERDAY.includes(TODAY.minusDays(1), TODAY));
    assertFalse(DateRange.YESTERDAY.includes(TODAY, TODAY));
    assertFalse(DateRange.YESTERDAY.includes(TODAY.minusDays(2), TODAY));
  }

  @Test
  void lastSevenDaysIncludesTodayAndSixDaysBack() {
    assertTrue(DateRange.LAST_7_DAYS.includes(TODAY, TODAY));
    assertTrue(DateRange.LAST_7_DAYS.includes(TODAY.minusDays(6), TODAY));
    assertFalse(DateRange.LAST_7_DAYS.includes(TODAY.minusDays(7), TODAY));
  }

  @Test
  void lastThirtyDaysIncludesTodayAndTwentyNineDaysBack() {
    assertTrue(DateRange.LAST_30_DAYS.includes(TODAY.minusDays(29), TODAY));
    assertFalse(DateRange.LAST_30_DAYS.includes(TODAY.minusDays(30), TODAY));
  }

  @Test
  void thisMonthStartsOnTheFirst() {
    LocalDate midMonth = LocalDate.of(2026, 3, 15);

    assertTrue(DateRange.THIS_MONTH.includes(LocalDate.of(2026, 3, 1), midMonth));
    assertFalse(DateRange.THIS_MONTH.includes(LocalDate.of(2026, 2, 28), midMonth));
  }

  @Test
  void rangesCrossMonthAndYearBoundaries() {
    LocalDate newYear = LocalDate.of(2027, 1, 1);

    assertTrue(DateRange.YESTERDAY.includes(LocalDate.of(2026, 12, 31), newYear));
    assertTrue(DateRange.LAST_7_DAYS.includes(LocalDate.of(2026, 12, 26), newYear));
    assertTrue(DateRange.LAST_30_DAYS.includes(TODAY.minusDays(29), TODAY));
    assertFalse(DateRange.THIS_MONTH.includes(LocalDate.of(2026, 12, 31), newYear));
  }

  @Test
  void futureDatesAreOutsideEveryRangeButAll() {
    LocalDate tomorrow = TODAY.plusDays(1);

    assertTrue(DateRange.ALL.includes(tomorrow, TODAY));
    for (DateRange range : DateRange.values()) {
      if (range != DateRange.ALL) {
        assertFalse(range.includes(tomorrow, TODAY), range.name());
      }
    }
  }
}
