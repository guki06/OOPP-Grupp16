package se.chalmers.oopp.group16.budget_app.utils.observers;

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

    assert sub1WasNotified.get();
    assert sub2WasNotified.get();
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

    assert !sub1WasNotified.get();
    assert sub2WasNotified.get();
    sub2.unsubscribe();
  }

  @Test
  void updatingObservableValueToAnotherValue_NotifiesListeners() {
    var value = new ObservableValue<>(0);

    AtomicBoolean subWasNotified = new AtomicBoolean(false);
    Subscription sub = value.subscribe(newVal -> subWasNotified.set(true));

    value.set(1);

    assert subWasNotified.get();
    sub.unsubscribe();
  }

  @Test
  void settingObservableValueToTheSameValue_DoesNotNotifyListeners() {
    var value = new ObservableValue<>(0);

    AtomicBoolean subWasNotified = new AtomicBoolean(false);
    Subscription sub = value.subscribe(newVal -> subWasNotified.set(true));

    value.set(0);

    assert !subWasNotified.get();
    sub.unsubscribe();
  }
}
