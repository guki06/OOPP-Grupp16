package se.chalmers.oopp.group16.budget_app.utils.observers;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;

public class ObservableValueTest {
  @Test
  void subscribersToObservableValue_AreNotifiedOnUpdates() {
    var value = new ObservableValue<>(0);

    AtomicBoolean sub1WasNotified = new AtomicBoolean(false);
    Subscription sub1 = value.subscribe(newVal -> sub1WasNotified.set(true));
    AtomicBoolean sub2WasNotified = new AtomicBoolean(false);
    Subscription sub2 = value.subscribe(newVal -> sub2WasNotified.set(true));

    value.set(1);

    assertTrue(sub1WasNotified.get());
    assertTrue(sub2WasNotified.get());
    sub1.unsubscribe();
    sub2.unsubscribe();
  }

  @Test
  void unsubscribingToObservableValue_StopsListeningForUpdates() {
    var value = new ObservableValue<>(0);

    AtomicBoolean sub1WasNotified = new AtomicBoolean(false);
    Subscription sub1 = value.subscribe(newVal -> sub1WasNotified.set(true));
    AtomicBoolean sub2WasNotified = new AtomicBoolean(false);
    Subscription sub2 = value.subscribe(newVal -> sub2WasNotified.set(true));

    sub1.unsubscribe();

    value.set(1);

    assertFalse(sub1WasNotified.get());
    assertTrue(sub2WasNotified.get());
    sub2.unsubscribe();
  }

  @Test
  void updatingObservableValueToAnotherValue_NotifiesListeners() {
    var value = new ObservableValue<>(0);

    AtomicBoolean subWasNotified = new AtomicBoolean(false);
    Subscription sub = value.subscribe(newVal -> subWasNotified.set(true));

    value.set(1);

    assertTrue(subWasNotified.get());
    sub.unsubscribe();
  }

  @Test
  void settingObservableValueToTheSameValue_DoesNotNotifyListeners() {
    var value = new ObservableValue<>(0);

    AtomicBoolean subWasNotified = new AtomicBoolean(false);
    Subscription sub = value.subscribe(newVal -> subWasNotified.set(true));

    value.set(0);

    assertFalse(subWasNotified.get());
    sub.unsubscribe();
  }
}
