package se.chalmers.oopp.group16.budget_app.model.statistics;

import java.time.LocalDate;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.Category;
import se.chalmers.oopp.group16.budget_app.model.transactions.TransactionsModel.Transaction;

final class Transactions {
  private static long nextId = 1;

  private Transactions() {}

  static Transaction income(String date, long kronor) {
    return transaction(date, null, kronor * 1000);
  }

  static Transaction expense(String date, String category, long kronor) {
    return transaction(date, category, -kronor * 1000);
  }

  static Transaction transaction(String date, String category, long milliunits) {
    return new Transaction(
        nextId++,
        LocalDate.parse(date),
        null,
        null,
        category == null ? null : new Category(category),
        Amount.fromMilliunits(milliunits));
  }

  static Amount kronor(long kronor) {
    return Amount.fromMilliunits(kronor * 1000);
  }
}
