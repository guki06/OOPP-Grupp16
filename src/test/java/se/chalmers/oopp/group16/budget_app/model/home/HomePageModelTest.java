package se.chalmers.oopp.group16.budget_app.model.home;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static se.chalmers.oopp.group16.budget_app.model.transactions.TestTransactions.kronor;
import static se.chalmers.oopp.group16.budget_app.model.transactions.TestTransactions.withId;

import java.time.Clock;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;
import se.chalmers.oopp.group16.budget_app.model.transactions.Transaction;
import se.chalmers.oopp.group16.budget_app.model.transactions.TransactionLedger;

class HomePageModelTest {
  private static final Clock DEC_10 =
      Clock.fixed(Instant.parse("2026-12-10T12:00:00Z"), ZoneOffset.UTC);

  private final Transaction salary = withId(1, "2026-12-01", null, 20_000);
  private final Transaction rent = withId(2, "2026-12-02", "Rent", -6_000);
  private final Transaction oldFood = withId(3, "2026-11-28", "Food", -500);
  private final HomePageModel page =
      new HomePageModel(TransactionLedger.of(List.of(salary, rent, oldFood)), DEC_10);

  @Test
  void summarisesOnlyTheCurrentMonth() {
    var month = page.currentMonth();

    assertEquals(YearMonth.of(2026, 12), month.month());
    assertEquals(kronor(20_000), month.totalIncome());
    assertEquals(kronor(6_000), month.totalExpenses());
  }

  @Test
  void listsTheLatestIncomesAndExpensesSeparately() {
    assertEquals(List.of(salary), page.recentIncomes(5));
    assertEquals(List.of(rent), page.recentExpenses(1));
  }

  @Test
  void notifiesWhenATransactionIsAdded() {
    int[] calls = {0};
    page.onChange(() -> calls[0]++);

    page.ledger().addTransaction(withId(4, "2026-12-09", null, -10));

    assertEquals(1, calls[0]);
  }
}
