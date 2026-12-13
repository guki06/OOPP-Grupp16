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
import se.chalmers.oopp.group16.budget_app.repository.PersistenceException;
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
    limits.save(new BudgetLimit(new Category("Rent"), Amount.ofKronor(5000)));
    limits.save(new BudgetLimit(new Category("Food"), Amount.ofKronor(2000)));

    assertEquals(
        List.of(
            new BudgetLimit(new Category("Food"), Amount.ofKronor(2000)),
            new BudgetLimit(new Category("Rent"), Amount.ofKronor(5000))),
        limits.findAll());
  }

  @Test
  void savingALimitCreatesItsCategory() throws Exception {
    limits.save(new BudgetLimit(new Category("Travel"), Amount.ofKronor(800)));

    assertEquals(
        List.of(new Category("Travel")),
        categories.findAll().stream().map(entry -> entry.category()).toList());
  }

  @Test
  void savingALimitForTheSameCategoryReplacesIt() throws Exception {
    limits.save(new BudgetLimit(new Category("Food"), Amount.ofKronor(2000)));
    limits.save(new BudgetLimit(new Category("food"), Amount.ofKronor(2500)));

    assertEquals(
        List.of(new BudgetLimit(new Category("Food"), Amount.ofKronor(2500))), limits.findAll());
  }

  @Test
  void deletingALimitKeepsTheOthers() throws Exception {
    limits.save(new BudgetLimit(new Category("Food"), Amount.ofKronor(2000)));
    limits.save(new BudgetLimit(new Category("Rent"), Amount.ofKronor(5000)));

    limits.delete(new Category("FOOD"));

    assertEquals(
        List.of(new BudgetLimit(new Category("Rent"), Amount.ofKronor(5000))), limits.findAll());
  }

  @Test
  void savedGoalsAreReadBackInCreationOrder() throws Exception {
    var trip = new SavingsGoal("Trip", Amount.ofKronor(10_000));
    var bike = new SavingsGoal("Bike", Amount.ofKronor(3000), Amount.ofKronor(500));
    goals.save(trip);
    goals.save(bike);

    assertEquals(List.of(trip, bike), goals.findAll());
  }

  @Test
  void savingAGoalWithTheSameNameUpdatesIt() throws Exception {
    var trip = new SavingsGoal("Trip", Amount.ofKronor(10_000));
    goals.save(trip);

    var afterDeposit = trip.deposit(Amount.ofKronor(1500));
    goals.save(afterDeposit);

    assertEquals(List.of(afterDeposit), goals.findAll());
  }

  @Test
  void deletingAGoalRemovesIt() throws Exception {
    var trip = new SavingsGoal("Trip", Amount.ofKronor(10_000));
    goals.save(trip);

    goals.delete(trip);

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
