package se.chalmers.oopp.group16.budget_app.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static se.chalmers.oopp.group16.budget_app.database.TestDatabase.createTestDb;
import static se.chalmers.oopp.group16.budget_app.database.TestDatabase.executeSql;

import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import se.chalmers.oopp.group16.budget_app.database.jdbc.JdbcTransactionRepository;
import se.chalmers.oopp.group16.budget_app.money.Amount;
import se.chalmers.oopp.group16.budget_app.transactions.TransactionsModel.Transaction;
import se.chalmers.oopp.group16.budget_app.utils.logger.LoggerFactory;

class JdbcTransactionRepositoryTest {
  private static final Transaction SALARY =
      new Transaction(
          10,
          LocalDate.of(2026, 1, 3),
          "Maestro",
          "Salary",
          "Income",
          Amount.fromMilliunits(25_000_000));
  private static final Transaction GROCERIES =
      new Transaction(
          20,
          LocalDate.of(2026, 1, 3),
          "Visa",
          "Groceries",
          "Food",
          Amount.fromMilliunits(-523_500));
  private static final Transaction COFFEE =
      new Transaction(
          30, LocalDate.of(2026, 1, 2), null, "Coffee", "Food", Amount.fromMilliunits(-42_500));

  @TempDir Path tempDir;

  private MigrationRunner runner;
  private JdbcTransactionRepository repository;

  @BeforeEach
  void setUp() throws Exception {
    var dataSource = createTestDb(tempDir);
    runner = new MigrationRunner(dataSource, LoggerFactory.createVoidLogger());
    runner.migrate();
    executeSql(
        dataSource,
        """
        INSERT INTO transactions (id, date, account, notes, category, amount_milliunits)
        VALUES (10, '2026-01-03', 'Maestro', 'Salary', 'Income', 25000000),
               (20, '2026-01-03', 'Visa', 'Groceries', 'Food', -523500),
               (30, '2026-01-02', NULL, 'Coffee', 'Food', -42500)
        """);
    repository = new JdbcTransactionRepository(dataSource);
  }

  @Test
  void findAllReturnsTransactionsByMostRecentDateThenHighestId() throws SQLException {
    assertEquals(List.of(GROCERIES, SALARY, COFFEE), repository.findAll());
  }

  @Test
  void rerunningMigrationPreservesTransactions() throws Exception {
    runner.migrate();

    assertEquals(List.of(GROCERIES, SALARY, COFFEE), repository.findAll());
  }

  @Test
  void deleteRemovesOnlyTheRequestedTransaction() throws SQLException {
    repository.delete(GROCERIES.id());

    assertEquals(List.of(SALARY, COFFEE), repository.findAll());
  }
}
