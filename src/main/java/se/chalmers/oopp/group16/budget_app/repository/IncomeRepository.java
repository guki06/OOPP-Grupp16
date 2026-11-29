package se.chalmers.oopp.group16.budget_app.repository;

import java.util.List;
import se.chalmers.oopp.group16.budget_app.budget.BudgetModel.RecentIncome;

public interface IncomeRepository {
  List<RecentIncome> findAll();

  void save(RecentIncome income);
}
