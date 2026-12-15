package se.chalmers.oopp.group16.budget_app.model.transactions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static se.chalmers.oopp.group16.budget_app.model.transactions.TestTransactions.withId;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class TransactionsPageModelTest {
  private static final Clock DEC_10 =
      Clock.fixed(Instant.parse("2026-12-10T12:00:00Z"), ZoneOffset.UTC);

  @Test
  void showsOnlyTheChosenRangeButLeavesTheLedgerWhole() {
    Transaction today = withId(1, "2026-12-10", null, -10);
    Transaction lastMonth = withId(2, "2026-11-20", null, -20);
    var ledger = TransactionLedger.of(List.of(today, lastMonth));
    var page = new TransactionsPageModel(ledger, DEC_10);

    page.setDateRange(DateRange.THIS_MONTH);

    assertEquals(List.of(today), page.getVisibleTransactions());
    assertEquals(2, ledger.getTransactions().size());
  }

  @Test
  void notifiesWhenTheRangeOrTheLedgerChanges() {
    var ledger = TransactionLedger.empty();
    var page = new TransactionsPageModel(ledger, DEC_10);
    var received = new ArrayList<List<Transaction>>();
    page.onVisibleTransactionsChange(received::add);

    page.setDateRange(DateRange.TODAY);
    ledger.addTransaction(withId(1, "2026-12-01", null, -1));

    assertEquals(List.of(List.of(), List.of()), received);
  }
}
