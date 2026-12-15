package se.chalmers.oopp.group16.budget_app.utils.observers;

import java.util.function.Consumer;

/**
 * A value that notifies subscribers when it changes. Part of the observer pattern that lets views
 * follow the model without the model knowing about the views.
 *
 * @param <T> the type of the value
 */
public interface Observable<T> {
  /** The current value. */
  public T get();

  /**
   * Calls {@code consumer} with the new value after every change, until the returned subscription
   * is cancelled.
   */
  public Subscription subscribe(Consumer<T> consumer);
}
