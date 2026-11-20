package se.chalmers.oopp.group16.budget_app.model;

import se.chalmers.oopp.group16.budget_app.model.Model.Page;

@FunctionalInterface
public interface PaginationListener {
  public abstract void handle(Page newPage);
}
