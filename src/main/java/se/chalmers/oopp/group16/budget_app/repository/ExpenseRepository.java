package se.chalmers.oopp.group16.budget_app.repository;

import java.util.List;
import se.chalmers.oopp.group16.budget_app.budget.BudgetModel.RecentExpense;

public interface ExpenseRepository {
  List<RecentExpense> findAll();

  void save(RecentExpense expense);
}
