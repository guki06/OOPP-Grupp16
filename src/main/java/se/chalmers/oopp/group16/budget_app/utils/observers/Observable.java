package se.chalmers.oopp.group16.budget_app.utils.observers;

import java.util.function.Consumer;

public interface Observable<T> {
  public T get();

  public Subscription subscribe(Consumer<T> consumer);
}
