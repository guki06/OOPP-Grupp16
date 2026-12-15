package se.chalmers.oopp.group16.budget_app.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
import se.chalmers.oopp.group16.budget_app.model.home.HomePageModel;
import se.chalmers.oopp.group16.budget_app.model.transactions.DateRange;
import se.chalmers.oopp.group16.budget_app.model.transactions.Transaction;
import se.chalmers.oopp.group16.budget_app.model.transactions.TransactionLedger;
import se.chalmers.oopp.group16.budget_app.model.transactions.TransactionsPageModel;
import se.chalmers.oopp.group16.budget_app.repository.CategoryRepository;
import se.chalmers.oopp.group16.budget_app.repository.PersistenceException;
import se.chalmers.oopp.group16.budget_app.repository.TransactionRepository;
import se.chalmers.oopp.group16.budget_app.repository.TransactionRepository.TransactionDraft;
import se.chalmers.oopp.group16.budget_app.service.TransactionsService.TransactionInput;
import se.chalmers.oopp.group16.budget_app.utils.logger.LoggerFactory;

class TransactionsServiceTest {
  private static final LocalDate TODAY = LocalDate.of(2026, 12, 13);
  private static final Clock CLOCK =
      Clock.fixed(Instant.parse("2026-12-13T12:00:00Z"), ZoneOffset.UTC);

  private FakeTransactionRepository repository;
  private FakeCategoryRepository categories;
  private TransactionLedger ledger;
  private TransactionsPageModel page;
  private TransactionsService service;

  @BeforeEach
  void setUp() {
    repository = new FakeTransactionRepository();
    categories = new FakeCategoryRepository();
    ledger = TransactionLedger.empty();
    page = new TransactionsPageModel(ledger, CLOCK);
    service =
        new TransactionsService(repository, categories, CLOCK, LoggerFactory.createVoidLogger());
  }

  private static TransactionInput input(String amount, boolean expense) {
    return new TransactionInput(TODAY, " Visa ", "Lunch", null, amount, expense);
  }

  @Test
  void createsAndAddsTheSavedTransactionExactlyOnce() throws PersistenceException {
    var received = new ArrayList<List<Transaction>>();
    ledger.onChange(received::add);

    Transaction saved = service.createTransaction(ledger, input("89,50", true));

    assertEquals(List.of(saved), ledger.getTransactions());
    assertEquals(Amount.fromMilliunits(-89_500), saved.amount());
    assertEquals("Visa", saved.account());
    assertEquals(1, received.size());
    assertEquals(1, repository.rows.size());
  }

  @Test
  void invalidInputIsRejectedBeforeSaving() {
    assertThrows(
        IllegalArgumentException.class, () -> service.createTransaction(ledger, input("0", true)));
    assertThrows(
        IllegalArgumentException.class,
        () ->
            service.createTransaction(
                ledger, new TransactionInput(null, "", "", null, "10", true)));

    assertTrue(ledger.getTransactions().isEmpty());
    assertTrue(repository.rows.isEmpty());
  }

  @Test
  void failedSaveLeavesTheLedgerUnchanged() {
    repository.failNext = true;

    assertThrows(
        PersistenceException.class, () -> service.createTransaction(ledger, input("10", true)));
    assertTrue(ledger.getTransactions().isEmpty());
  }

  @Test
  void editsATransaction() throws PersistenceException {
    Transaction original = service.createTransaction(ledger, input("10", true));

    Transaction edited = service.editTransaction(ledger, original, input("25", false));

    assertEquals(original.id(), edited.id());
    assertEquals(Amount.fromMilliunits(25_000), edited.amount());
    assertEquals(List.of(edited), ledger.getTransactions());
  }

  @Test
  void anUnchangedAmountIsComparedAsANumberAndKept() throws PersistenceException {
    Transaction original =
        repository.create(
            new TransactionDraft(
                LocalDate.of(2026, 12, 1), null, "", null, Amount.fromMilliunits(-12_345)));
    ledger.addTransaction(original);

    Transaction edited = service.editTransaction(ledger, original, input("12,3450", true));

    assertEquals(original.amount(), edited.amount());
  }

  @Test
  void failedEditKeepsTheOriginal() throws PersistenceException {
    Transaction original = service.createTransaction(ledger, input("10", true));
    repository.failNext = true;

    assertThrows(
        PersistenceException.class,
        () -> service.editTransaction(ledger, original, input("25", true)));
    assertEquals(List.of(original), ledger.getTransactions());
  }

  @Test
  void deletesATransaction() throws PersistenceException {
    Transaction saved = service.createTransaction(ledger, input("10", true));

    assertTrue(service.deleteTransaction(ledger, saved));

    assertTrue(ledger.getTransactions().isEmpty());
    assertTrue(repository.rows.isEmpty());
  }

  @Test
  void failedDeleteKeepsTheTransaction() throws PersistenceException {
    Transaction saved = service.createTransaction(ledger, input("10", true));
    repository.failNext = true;

    assertFalse(service.deleteTransaction(ledger, saved));
    assertEquals(List.of(saved), ledger.getTransactions());
  }

  @Test
  void registersTodayWithANewCategory() throws PersistenceException {
    Transaction saved = service.registerToday(ledger, " food ", "150", true);

    assertEquals(TODAY, saved.date());
    assertEquals("", saved.notes(), "the database column is NOT NULL");
    assertEquals(Category.of("Food"), saved.category());
    assertEquals(Amount.fromMilliunits(-150_000), saved.amount());
    assertEquals(List.of(saved), ledger.getTransactions());

    service.registerToday(ledger, "FOOD", "10", true);
    assertEquals(1, categories.byKey.size());
  }

  @Test
  void registersTodayWithoutACategory() throws PersistenceException {
    Transaction saved = service.registerToday(ledger, "  ", "1000", false);

    assertNull(saved.category());
    assertTrue(saved.isIncome());
  }

  @Test
  void selectingADateRangeOnlyChangesTheFilter() throws PersistenceException {
    service.createTransaction(
        ledger, new TransactionInput(TODAY.minusMonths(2), "", "", null, "10", true));

    service.selectDateRange(page, DateRange.THIS_MONTH);

    assertTrue(page.getVisibleTransactions().isEmpty());
    assertEquals(1, ledger.getTransactions().size());
  }

  @Test
  void eachPageLoadsItsOwnCopyOfTheStoredTransactions() throws PersistenceException {
    Transaction saved = service.createTransaction(ledger, input("10", true));

    TransactionsPageModel transactionsPage = service.loadTransactionsPage();
    HomePageModel homePage = service.loadHomePage();
    service.deleteTransaction(transactionsPage.ledger(), saved);

    assertTrue(transactionsPage.getVisibleTransactions().isEmpty());
    assertEquals(List.of(saved), homePage.recentExpenses(5));
    assertTrue(service.loadHomePage().recentExpenses(5).isEmpty());
  }

  @Test
  void failedLoadIsReported() {
    repository.failFindAll = true;

    assertThrows(PersistenceException.class, service::loadTransactionsPage);
    assertThrows(PersistenceException.class, service::loadHomePage);
  }

  private final class FakeTransactionRepository implements TransactionRepository {
    final Map<Long, Transaction> rows = new LinkedHashMap<>();
    boolean failNext;
    boolean failFindAll;
    private long nextId = 1;

    private void maybeFail() throws PersistenceException {
      if (failNext) {
        failNext = false;
        throw new PersistenceException("Simulated failure");
      }
    }

    @Override
    public List<Transaction> findAll() throws PersistenceException {
      if (failFindAll) {
        throw new PersistenceException("Simulated failure");
      }
      return List.copyOf(rows.values());
    }

    @Override
    public Transaction create(TransactionDraft draft) throws PersistenceException {
      maybeFail();
      return store(nextId++, draft);
    }

    @Override
    public Transaction edit(long id, TransactionDraft draft) throws PersistenceException {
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
    public void delete(long id) throws PersistenceException {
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
