package se.chalmers.oopp.group16.budget_app.utils.observers;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * A list that notifies subscribers after every change.
 *
 * @param <T> the type of the elements
 */
public class ObservableList<T> implements Observable<List<T>> {
  private final List<T> list = new ArrayList<>();
  private final List<Consumer<List<T>>> listeners = new ArrayList<>();

  @Override
  public List<T> get() {
    return list;
  }

  /** Adds {@code value} at the end and notifies subscribers. */
  public void add(T value) {
    list.add(value);

    for (var listener : listeners) {
      listener.accept(list);
    }
  }

  /** Removes the first occurrence of {@code value} and notifies subscribers. */
  public void remove(T value) {
    if (list.remove(value)) {
      for (var listener : listeners) {
        listener.accept(list);
      }
    }
  }

  /** Replaces the element at {@code index} and notifies subscribers. */
  public void set(int index, T value) {
    list.set(index, value);

    for (var listener : listeners) {
      listener.accept(list);
    }
  }

  @Override
  public Subscription subscribe(Consumer<List<T>> consumer) {
    listeners.add(consumer);
    return () -> listeners.remove(consumer);
  }
}
