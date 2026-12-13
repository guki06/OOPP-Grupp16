package se.chalmers.oopp.group16.budget_app.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.Category;
import se.chalmers.oopp.group16.budget_app.model.transactions.DateRange;
import se.chalmers.oopp.group16.budget_app.model.transactions.Transaction;
import se.chalmers.oopp.group16.budget_app.model.transactions.TransactionFilter;
import se.chalmers.oopp.group16.budget_app.model.transactions.TransactionLedger;
import se.chalmers.oopp.group16.budget_app.repository.CategoryRepository;
import se.chalmers.oopp.group16.budget_app.repository.TransactionRepository;
import se.chalmers.oopp.group16.budget_app.service.TransactionsService.TransactionInput;
import se.chalmers.oopp.group16.budget_app.utils.logger.LoggerFactory;

class TransactionsServiceTest {
  private static final LocalDate TODAY = LocalDate.of(2026, 12, 13);
  private static final Clock CLOCK =
      Clock.fixed(Instant.parse("2026-12-13T12:00:00Z"), ZoneOffset.UTC);

  private FakeTransactionRepository repository;
  private FakeCategoryRepository categories;
  private TransactionLedger ledger;
  private TransactionFilter filter;
  private TransactionsService service;

  @BeforeEach
  void setUp() {
    repository = new FakeTransactionRepository();
    categories = new FakeCategoryRepository();
    ledger = new TransactionLedger();
    filter = new TransactionFilter(ledger, CLOCK);
    service =
        new TransactionsService(
            ledger, filter, repository, categories, CLOCK, LoggerFactory.createVoidLogger());
  }

  private static TransactionInput input(String amount, boolean expense) {
    return new TransactionInput(TODAY, " Visa ", "Lunch", null, amount, expense);
  }

  @Test
  void createsAndAddsTheSavedTransactionExactlyOnce() throws SQLException {
    var received = new ArrayList<List<Transaction>>();
    ledger.onChange(received::add);

    Transaction saved = service.createTransaction(input("89,50", true));

    assertEquals(List.of(saved), ledger.getTransactions());
    assertEquals(Amount.fromMilliunits(-89_500), saved.amount());
    assertEquals("Visa", saved.account());
    assertEquals(1, received.size());
    assertEquals(1, repository.rows.size());
  }

  @Test
  void invalidInputIsRejectedBeforeSaving() {
    assertThrows(IllegalArgumentException.class, () -> service.createTransaction(input("0", true)));
    assertThrows(
        IllegalArgumentException.class,
        () -> service.createTransaction(new TransactionInput(null, "", "", null, "10", true)));

    assertTrue(ledger.isEmpty());
    assertTrue(repository.rows.isEmpty());
  }

  @Test
  void failedSaveLeavesTheLedgerUnchanged() {
    repository.failNext = true;

    assertThrows(SQLException.class, () -> service.createTransaction(input("10", true)));
    assertTrue(ledger.isEmpty());
  }

  @Test
  void editsATransaction() throws SQLException {
    Transaction original = service.createTransaction(input("10", true));

    Transaction edited = service.editTransaction(original, input("25", false));

    assertEquals(original.id(), edited.id());
    assertEquals(Amount.ofKronor(25), edited.amount());
    assertEquals(List.of(edited), ledger.getTransactions());
  }

  @Test
  void failedEditKeepsTheOriginal() throws SQLException {
    Transaction original = service.createTransaction(input("10", true));
    repository.failNext = true;

    assertThrows(SQLException.class, () -> service.editTransaction(original, input("25", true)));
    assertEquals(List.of(original), ledger.getTransactions());
  }

  @Test
  void deletesATransaction() throws SQLException {
    Transaction saved = service.createTransaction(input("10", true));

    assertTrue(service.deleteTransaction(saved));

    assertTrue(ledger.isEmpty());
    assertTrue(repository.rows.isEmpty());
  }

  @Test
  void failedDeleteKeepsTheTransaction() throws SQLException {
    Transaction saved = service.createTransaction(input("10", true));
    repository.failNext = true;

    assertFalse(service.deleteTransaction(saved));
    assertEquals(List.of(saved), ledger.getTransactions());
  }

  @Test
  void registersTodayWithANewCategory() throws SQLException {
    Transaction saved = service.registerToday(" food ", "150", true);

    assertEquals(TODAY, saved.date());
    assertEquals("", saved.notes(), "the database column is NOT NULL");
    assertEquals(new Category("Food"), saved.category());
    assertEquals(Amount.ofKronor(-150), saved.amount());
    assertEquals(List.of(saved), ledger.getTransactions());

    service.registerToday("FOOD", "10", true);
    assertEquals(1, categories.byKey.size());
  }

  @Test
  void registersTodayWithoutACategory() throws SQLException {
    Transaction saved = service.registerToday("  ", "1000", false);

    assertNull(saved.category());
    assertTrue(saved.isIncome());
  }

  @Test
  void selectingADateRangeOnlyChangesTheFilter() throws SQLException {
    service.createTransaction(new TransactionInput(TODAY.minusMonths(2), "", "", null, "10", true));

    service.selectDateRange(DateRange.THIS_MONTH);

    assertTrue(filter.getVisibleTransactions().isEmpty());
    assertEquals(1, ledger.getTransactions().size());
  }

  private final class FakeTransactionRepository implements TransactionRepository {
    final Map<Long, Transaction> rows = new LinkedHashMap<>();
    boolean failNext;
    private long nextId = 1;

    private void maybeFail() throws SQLException {
      if (failNext) {
        failNext = false;
        throw new SQLException("Simulated failure");
      }
    }

    @Override
    public List<Transaction> findAll() {
      return List.copyOf(rows.values());
    }

    @Override
    public Transaction create(TransactionDraft draft) throws SQLException {
      maybeFail();
      return store(nextId++, draft);
    }

    @Override
    public Transaction edit(long id, TransactionDraft draft) throws SQLException {
      maybeFail();
      return store(id, draft);
    }

    private Transaction store(long id, TransactionDraft draft) {
      Category category = draft.categoryId() == null ? null : categories.byId(draft.categoryId());
      var transaction =
          new Transaction(
              id, draft.date(), draft.account(), draft.notes(), category, draft.amount());
      rows.put(id, transaction);
      return transaction;
    }

    @Override
    public void delete(long id) throws SQLException {
      maybeFail();
      rows.remove(id);
    }
  }

  private static final class FakeCategoryRepository implements CategoryRepository {
    final Map<String, CategoryEntry> byKey = new LinkedHashMap<>();

    Category byId(long id) {
      return byKey.values().stream()
          .filter(entry -> entry.id() == id)
          .findFirst()
          .orElseThrow()
          .category();
    }

    @Override
    public List<CategoryEntry> findAll() {
      return List.copyOf(byKey.values());
    }

    @Override
    public CategoryEntry findOrCreate(Category category) {
      return byKey.computeIfAbsent(
          category.matchingKey(), key -> new CategoryEntry(byKey.size() + 1, category));
    }
  }
}
