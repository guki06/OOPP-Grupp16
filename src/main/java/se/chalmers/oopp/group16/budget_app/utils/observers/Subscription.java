package se.chalmers.oopp.group16.budget_app.utils.observers;

/**
 * A registration with an {@link Observable}. A view unsubscribes when it is removed, so that the
 * model does not keep it alive.
 */
@FunctionalInterface
public interface Subscription {
  void unsubscribe();
}
