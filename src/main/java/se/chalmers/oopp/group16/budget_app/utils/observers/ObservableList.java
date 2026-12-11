package se.chalmers.oopp.group16.budget_app.utils.observers;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ObservableList<T> implements Observable<List<T>> {
  private final List<T> list = new ArrayList<>();
  private final List<Consumer<List<T>>> listeners = new ArrayList<>();

  @Override
  public List<T> get() {
    return list;
  }

  public void add(T value) {
    list.add(value);

    for (var listener : listeners) {
      listener.accept(list);
    }
  }

  public void remove(T value) {
    if (list.remove(value)) {
      for (var listener : listeners) {
        listener.accept(list);
      }
    }
  }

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
