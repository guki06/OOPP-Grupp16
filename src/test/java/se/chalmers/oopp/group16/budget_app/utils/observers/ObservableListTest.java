package se.chalmers.oopp.group16.budget_app.utils.observers;

import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;

public class ObservableListTest {
  @Test
  void subscribersToObservableList_AreNotifiedOnUpdates() {
    var list = new ObservableList<Integer>();

    AtomicBoolean sub1WasNotified = new AtomicBoolean(false);
    Subscription sub1 = list.subscribe(newList -> sub1WasNotified.set(true));
    AtomicBoolean sub2WasNotified = new AtomicBoolean(false);
    Subscription sub2 = list.subscribe(newList -> sub2WasNotified.set(true));

    list.add(0);

    assert sub1WasNotified.get();
    assert sub2WasNotified.get();
    sub1.unsubscribe();
    sub2.unsubscribe();
  }

  @Test
  void unsubscribingToObservableList_StopsListeningForUpdates() {
    var list = new ObservableList<Integer>();

    AtomicBoolean sub1WasNotified = new AtomicBoolean(false);
    Subscription sub1 = list.subscribe(newList -> sub1WasNotified.set(true));
    AtomicBoolean sub2WasNotified = new AtomicBoolean(false);
    Subscription sub2 = list.subscribe(newList -> sub2WasNotified.set(true));

    sub1.unsubscribe();

    list.add(0);

    assert !sub1WasNotified.get();
    assert sub2WasNotified.get();
    sub2.unsubscribe();
  }

  @Test
  void removingAnIncludedItemFromObservableList_NotifiesListeners() {
    var list = new ObservableList<Integer>();

    list.add(0);

    AtomicBoolean subWasNotified = new AtomicBoolean(false);
    Subscription sub = list.subscribe(newList -> subWasNotified.set(true));

    list.remove(0);

    assert subWasNotified.get();
    sub.unsubscribe();
  }

  @Test
  void removingAnExcludedItemFromObservableList_DoesNotNotifyListeners() {
    var list = new ObservableList<Integer>();

    list.add(0);

    AtomicBoolean subWasNotified = new AtomicBoolean(false);
    Subscription sub = list.subscribe(newList -> subWasNotified.set(true));

    list.remove(1);

    assert !subWasNotified.get();
    sub.unsubscribe();
  }
}
