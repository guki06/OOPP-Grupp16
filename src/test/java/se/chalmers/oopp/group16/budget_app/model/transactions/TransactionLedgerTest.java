package se.chalmers.oopp.group16.budget_app.model.transactions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static se.chalmers.oopp.group16.budget_app.model.transactions.TestTransactions.kronor;
import static se.chalmers.oopp.group16.budget_app.model.transactions.TestTransactions.withId;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.Category;

class TransactionLedgerTest {
  private static final Transaction SALARY = withId(1, "2026-12-01", "Income", 1000);
  private static final Transaction FOOD = withId(2, "2026-12-05", "Food", -200);
  private static final Transaction RENT = withId(3, "2026-12-03", "Housing", -500);

  @Test
  void addsATransaction() {
    var ledger = new TransactionLedger();

    ledger.addTransaction(SALARY);

    assertEquals(List.of(SALARY), ledger.getTransactions());
  }

  @Test
  void removesATransaction() {
    var ledger = new TransactionLedger(List.of(SALARY, FOOD));

    ledger.removeTransaction(FOOD);

    assertEquals(List.of(SALARY), ledger.getTransactions());
  }

  @Test
  void replacesATransactionWithTheSameId() {
    var ledger = new TransactionLedger(List.of(SALARY, FOOD));
    Transaction cheaperFood = withId(2, "2026-12-05", "Food", -150);

    ledger.replaceTransaction(cheaperFood);

    assertEquals(cheaperFood, ledger.findById(2).orElseThrow());
    assertEquals(2, ledger.getTransactions().size());
  }

  @Test
  void replacingAnUnknownTransactionFails() {
    var ledger = new TransactionLedger(List.of(SALARY));

    assertThrows(IllegalArgumentException.class, () -> ledger.replaceTransaction(FOOD));
    assertEquals(List.of(SALARY), ledger.getTransactions());
  }

  @Test
  void rejectsDuplicateIds() {
    var ledger = new TransactionLedger(List.of(SALARY));

    assertThrows(
        IllegalArgumentException.class,
        () -> ledger.addTransaction(withId(1, "2026-12-02", null, 5)));
    assertEquals(List.of(SALARY), ledger.getTransactions());
  }

  @Test
  void balanceIsIncomeMinusExpenses() {
    var ledger = new TransactionLedger(List.of(SALARY, FOOD, RENT));

    assertEquals(kronor(300), ledger.getBalance());
  }

  @Test
  void recentTransactionsAreNewestFirst() {
    var ledger = new TransactionLedger(List.of(SALARY, FOOD, RENT));

    assertEquals(List.of(FOOD, RENT), ledger.getRecentTransactions(2));
    assertEquals(List.of(FOOD, RENT), ledger.getRecentExpenses(5));
    assertEquals(List.of(SALARY), ledger.getRecentIncomes(5));
  }

  @Test
  void sameDayTransactionsAreOrderedByNewestId() {
    Transaction first = withId(10, "2026-12-05", null, -1);
    Transaction second = withId(11, "2026-12-05", null, -2);
    var ledger = new TransactionLedger(List.of(first, second));

    assertEquals(List.of(second, first), ledger.getTransactions());
  }

  @Test
  void filtersByCategory() {
    var ledger = new TransactionLedger(List.of(SALARY, FOOD, RENT));

    assertEquals(List.of(FOOD), ledger.getTransactions(new Category("food")));
  }

  @Test
  void filtersByDateRange() {
    var ledger = new TransactionLedger(List.of(SALARY, FOOD, RENT));

    assertEquals(
        List.of(FOOD, RENT),
        ledger.getTransactions(DateRange.LAST_7_DAYS, LocalDate.of(2026, 12, 8)));
  }

  @Test
  void filteringKeepsTheCompleteHistory() {
    var ledger = new TransactionLedger(List.of(SALARY, FOOD, RENT));

    ledger.getTransactions(DateRange.TODAY, LocalDate.of(2026, 12, 5));
    ledger.getTransactions(new Category("Food"));

    assertEquals(3, ledger.getTransactions().size());
  }

  @Test
  void emptyLedger() {
    var ledger = new TransactionLedger();

    assertTrue(ledger.isEmpty());
    assertEquals(Amount.ZERO, ledger.getBalance());
    assertTrue(ledger.getRecentTransactions(5).isEmpty());
  }

  @Test
  void notifiesObserversWhenTransactionsChange() {
    var ledger = new TransactionLedger();
    var received = new ArrayList<List<Transaction>>();
    ledger.onChange(received::add);

    ledger.addTransaction(SALARY);
    ledger.addTransaction(FOOD);
    ledger.removeTransaction(SALARY);

    assertEquals(List.of(List.of(SALARY), List.of(FOOD, SALARY), List.of(FOOD)), received);
  }

  @Test
  void unsubscribedObserversReceiveNoUpdates() {
    var ledger = new TransactionLedger();
    var received = new ArrayList<List<Transaction>>();
    var subscription = ledger.onChange(received::add);

    subscription.unsubscribe();
    ledger.addTransaction(SALARY);

    assertTrue(received.isEmpty());
  }
}
