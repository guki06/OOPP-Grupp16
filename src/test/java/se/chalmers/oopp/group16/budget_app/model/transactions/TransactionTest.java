package se.chalmers.oopp.group16.budget_app.model.transactions;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static se.chalmers.oopp.group16.budget_app.model.transactions.TestTransactions.expense;
import static se.chalmers.oopp.group16.budget_app.model.transactions.TestTransactions.income;

import java.time.LocalDate;
import java.time.YearMonth;
import org.junit.jupiter.api.Test;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.Category;

class TransactionTest {
  @Test
  void positiveAmountIsAnIncome() {
    Transaction salary = income("2026-12-01", 100);

    assertTrue(salary.isIncome());
    assertFalse(salary.isExpense());
  }

  @Test
  void negativeAmountIsAnExpense() {
    Transaction coffee = expense("2026-12-01", "Food", 40);

    assertTrue(coffee.isExpense());
    assertFalse(coffee.isIncome());
  }

  @Test
  void requiresDateAndAmount() {
    assertThrows(
        NullPointerException.class,
        () -> new Transaction(1, null, null, null, null, Amount.fromMilliunits(1_000)));
    assertThrows(
        NullPointerException.class,
        () -> new Transaction(1, LocalDate.of(2026, 1, 1), null, null, Category.of("Food"), null));
  }

  @Test
  void belongsToItsOwnMonthOnly() {
    Transaction transaction = income("2026-12-31", 100);

    assertTrue(transaction.belongsTo(YearMonth.of(2026, 12)));
    assertFalse(transaction.belongsTo(YearMonth.of(2026, 11)));
  }

  @Test
  void monthMembershipRespectsTheYear() {
    Transaction newYear = income("2027-01-01", 100);

    assertTrue(newYear.belongsTo(YearMonth.of(2027, 1)));
    assertFalse(newYear.belongsTo(YearMonth.of(2026, 1)));
    assertFalse(newYear.belongsTo(YearMonth.of(2026, 12)));
  }
}
