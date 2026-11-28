package se.chalmers.oopp.group16.budget_app.utils.observers;

@FunctionalInterface
public interface Subscription {
  void unsubscribe();
}
