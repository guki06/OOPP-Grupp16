package se.chalmers.oopp.group16.budget_app.utils.observers;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ObservableValue<T> implements Observable<T> {
  private T value;
  private final List<Consumer<T>> listeners = new ArrayList<>();

  public ObservableValue(T initialValue) {
    this.value = initialValue;
  }

  @Override
  public T get() {
    return value;
  }

  public void set(T value) {
    if (value.equals(this.value)) return;

    this.value = value;

    for (var listener : listeners) {
      listener.accept(value);
    }
  }

  @Override
  public Subscription subscribe(Consumer<T> consumer) {
    listeners.add(consumer);
    return () -> listeners.remove(consumer);
  }
}
