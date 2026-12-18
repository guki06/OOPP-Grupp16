package se.chalmers.oopp.group16.budget_app.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static se.chalmers.oopp.group16.budget_app.database.TestDatabase.createTestDb;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import se.chalmers.oopp.group16.budget_app.database.jdbc.JdbcBudgetLimitRepository;
import se.chalmers.oopp.group16.budget_app.database.jdbc.JdbcCategoryRepository;
import se.chalmers.oopp.group16.budget_app.database.jdbc.JdbcSavingsGoalRepository;
import se.chalmers.oopp.group16.budget_app.model.Amount;
import se.chalmers.oopp.group16.budget_app.model.Category;
import se.chalmers.oopp.group16.budget_app.model.budget.BudgetLimit;
import se.chalmers.oopp.group16.budget_app.model.savings.SavingsGoal;
import se.chalmers.oopp.group16.budget_app.utils.PersistenceException;
import se.chalmers.oopp.group16.budget_app.utils.logger.LoggerFactory;

class JdbcBudgetAndSavingsRepositoryTest {
  @TempDir Path tempDir;

  private JdbcBudgetLimitRepository limits;
  private JdbcSavingsGoalRepository goals;
  private JdbcCategoryRepository categories;

  @BeforeEach
  void setUp() throws Exception {
    var dataSource = createTestDb(tempDir);
    new MigrationRunner(dataSource, LoggerFactory.createVoidLogger()).migrate();
    limits = new JdbcBudgetLimitRepository(dataSource);
    goals = new JdbcSavingsGoalRepository(dataSource);
    categories = new JdbcCategoryRepository(dataSource);
  }

  @Test
  void savedLimitsAreReadBackOrderedByCategory() throws Exception {
    limits.insertOrUpdate(Category.of("Rent"), Amount.fromMilliunits(5000_000));
    limits.insertOrUpdate(Category.of("Food"), Amount.fromMilliunits(2000_000));

    assertEquals(
        List.of(
            BudgetLimit.of(Category.of("Food"), Amount.fromMilliunits(2000_000)),
            BudgetLimit.of(Category.of("Rent"), Amount.fromMilliunits(5000_000))),
        limits.findAll());
  }

  @Test
  void savingALimitCreatesItsCategory() throws Exception {
    limits.insertOrUpdate(Category.of("Travel"), Amount.fromMilliunits(800_000));

    assertEquals(
        List.of("Travel"),
        categories.findAll().stream().map(entry -> entry.category().name()).toList());
  }

  @Test
  void savingALimitReusesAnExistingCategory() throws Exception {
    long id = categories.findOrCreate(Category.of("Food")).id();

    limits.insertOrUpdate(Category.of("food"), Amount.fromMilliunits(2000_000));

    var stored = categories.findAll();
    assertEquals(1, stored.size());
    assertEquals(id, stored.get(0).id());
    assertEquals("Food", stored.get(0).category().name());
  }

  @Test
  void savingALimitForTheSameCategoryReplacesIt() throws Exception {
    limits.insertOrUpdate(Category.of("Food"), Amount.fromMilliunits(2000_000));
    limits.insertOrUpdate(Category.of("food"), Amount.fromMilliunits(2500_000));

    assertEquals(
        List.of(BudgetLimit.of(Category.of("Food"), Amount.fromMilliunits(2500_000))),
        limits.findAll());
  }

  @Test
  void deletingALimitKeepsTheOthers() throws Exception {
    limits.insertOrUpdate(Category.of("Food"), Amount.fromMilliunits(2000_000));
    limits.insertOrUpdate(Category.of("Rent"), Amount.fromMilliunits(5000_000));

    limits.deleteByKey(Category.of("FOOD").matchingKey());

    assertEquals(
        List.of(BudgetLimit.of(Category.of("Rent"), Amount.fromMilliunits(5000_000))),
        limits.findAll());
  }

  @Test
  void savedGoalsAreReadBackInCreationOrder() throws Exception {
    var trip = SavingsGoal.of("Trip", Amount.fromMilliunits(10_000_000));
    var bike =
        SavingsGoal.of("Bike", Amount.fromMilliunits(3000_000), Amount.fromMilliunits(500_000));
    goals.insertOrUpdate(trip.name(), trip.targetAmount(), trip.savedAmount());
    goals.insertOrUpdate(bike.name(), bike.targetAmount(), bike.savedAmount());

    assertEquals(List.of(trip, bike), goals.findAll());
  }

  @Test
  void savingAGoalWithTheSameNameUpdatesIt() throws Exception {
    var trip = SavingsGoal.of("Trip", Amount.fromMilliunits(10_000_000));
    goals.insertOrUpdate(trip.name(), trip.targetAmount(), trip.savedAmount());

    var afterDeposit = trip.deposit(Amount.fromMilliunits(1500_000));
    goals.insertOrUpdate(
        afterDeposit.name(), afterDeposit.targetAmount(), afterDeposit.savedAmount());

    assertEquals(List.of(afterDeposit), goals.findAll());
  }

  @Test
  void deletingAGoalRemovesIt() throws Exception {
    var trip = SavingsGoal.of("Trip", Amount.fromMilliunits(10_000_000));
    goals.insertOrUpdate(trip.name(), trip.targetAmount(), trip.savedAmount());

    goals.deleteByKey(trip.nameKey());

    assertTrue(goals.findAll().isEmpty());
  }

  @Test
  void databaseErrorsAreWrappedInPersistenceException() throws Exception {
    var unmigrated = createTestDb(java.nio.file.Files.createDirectories(tempDir.resolve("empty")));
    var repository = new JdbcSavingsGoalRepository(unmigrated);

    var error = assertThrows(PersistenceException.class, repository::findAll);
    assertTrue(error.getCause() instanceof java.sql.SQLException);
  }
}
