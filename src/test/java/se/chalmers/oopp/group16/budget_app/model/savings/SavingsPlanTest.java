package se.chalmers.oopp.group16.budget_app.model.savings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se.chalmers.oopp.group16.budget_app.model.Amount;

class SavingsPlanTest {
  private SavingsPlan plan;
  private SavingsGoal trip;
  private SavingsGoal laptop;

  @BeforeEach
  void setUp() {
    plan = new SavingsPlan();
    trip = new SavingsGoal("Trip", Amount.ofKronor(10_000));
    laptop = new SavingsGoal("Laptop", Amount.ofKronor(8_000), Amount.ofKronor(1_000));
    plan.addGoal(trip);
    plan.addGoal(laptop);
  }

  @Test
  void addsAndRetrievesGoals() {
    assertEquals(List.of(trip, laptop), plan.getGoals());
  }

  @Test
  void removesAGoal() {
    plan.removeGoal(trip);

    assertEquals(List.of(laptop), plan.getGoals());
  }

  @Test
  void depositsIntoOneGoalAndKeepsTheOthers() {
    SavingsGoal updated = plan.deposit(trip, Amount.ofKronor(500));

    assertEquals(Amount.ofKronor(500), updated.savedAmount());
    assertEquals(List.of(updated, laptop), plan.getGoals());
  }

  @Test
  void totalSavedSumsAllGoals() {
    plan.deposit(trip, Amount.ofKronor(500));

    assertEquals(Amount.ofKronor(1_500), plan.getTotalSaved());
  }

  @Test
  void invalidOperationsLeaveThePlanUnchanged() {
    var received = new ArrayList<List<SavingsGoal>>();
    plan.onChange(received::add);

    assertThrows(IllegalArgumentException.class, () -> plan.deposit(trip, Amount.ZERO));
    assertThrows(
        IllegalArgumentException.class,
        () -> plan.deposit(new SavingsGoal("Unknown", Amount.ofKronor(1)), Amount.ofKronor(1)));
    assertThrows(
        IllegalArgumentException.class,
        () -> plan.addGoal(new SavingsGoal("trip", Amount.ofKronor(1))));

    assertEquals(List.of(trip, laptop), plan.getGoals());
    assertTrue(received.isEmpty());
  }

  @Test
  void notifiesObserversAfterSuccessfulChanges() {
    var received = new ArrayList<List<SavingsGoal>>();
    var subscription = plan.onChange(received::add);

    SavingsGoal updated = plan.deposit(trip, Amount.ofKronor(1));
    plan.removeGoal(laptop);
    subscription.unsubscribe();
    plan.removeGoal(updated);

    assertEquals(List.of(List.of(updated, laptop), List.of(updated)), received);
  }

  @Test
  void startsWithStoredGoals() {
    var restored = new SavingsPlan(List.of(trip, laptop));

    assertEquals(List.of(trip, laptop), restored.getGoals());
  }

  @Test
  void rejectsStoredGoalsWithTheSameName() {
    var copy = new SavingsGoal("TRIP", Amount.ofKronor(1));

    assertThrows(IllegalArgumentException.class, () -> new SavingsPlan(List.of(trip, copy)));
  }

  @Test
  void checkCanAddDoesNotChangeThePlan() {
    plan.checkCanAdd(new SavingsGoal("Bike", Amount.ofKronor(3_000)));
    assertThrows(
        IllegalArgumentException.class,
        () -> plan.checkCanAdd(new SavingsGoal("laptop", Amount.ofKronor(1))));

    assertEquals(List.of(trip, laptop), plan.getGoals());
  }

  @Test
  void replaceGoalKeepsItsPosition() {
    var updated = trip.deposit(Amount.ofKronor(500));

    plan.replaceGoal(trip, updated);

    assertEquals(List.of(updated, laptop), plan.getGoals());
  }

  @Test
  void replaceGoalRejectsAGoalWithAnotherName() {
    var other = new SavingsGoal("Bike", Amount.ofKronor(3_000));

    assertThrows(IllegalArgumentException.class, () -> plan.replaceGoal(trip, other));
    assertEquals(List.of(trip, laptop), plan.getGoals());
  }

  @Test
  void requireGoalRejectsAGoalThatIsNotInThePlan() {
    var removed = new SavingsGoal("Bike", Amount.ofKronor(3_000));

    assertEquals(trip, plan.requireGoal(trip));
    assertThrows(IllegalArgumentException.class, () -> plan.requireGoal(removed));
  }
}
