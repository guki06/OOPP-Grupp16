package se.chalmers.oopp.group16.budget_app.model.transactions;

import java.time.LocalDate;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.Category;

/** Builders for transactions in tests. */
public final class TestTransactions {
  private static long nextId = 1_000_000;

  private TestTransactions() {}

  public static Transaction income(String date, long kronor) {
    return transaction(date, null, kronor * 1000);
  }

  public static Transaction expense(String date, String category, long kronor) {
    return transaction(date, category, -kronor * 1000);
  }

  public static Transaction transaction(String date, String category, long milliunits) {
    return new Transaction(
        nextId++,
        LocalDate.parse(date),
        null,
        null,
        category == null ? null : Category.of(category),
        Amount.fromMilliunits(milliunits));
  }

  public static Transaction withId(long id, String date, String category, long kronor) {
    return new Transaction(
        id,
        LocalDate.parse(date),
        null,
        null,
        category == null ? null : Category.of(category),
        Amount.fromMilliunits(kronor * 1000));
  }

  public static Amount kronor(long kronor) {
    return Amount.fromMilliunits(kronor * 1000);
  }
}
