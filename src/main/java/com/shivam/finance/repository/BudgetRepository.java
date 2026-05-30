package com.shivam.finance.repository;

import com.shivam.finance.model.Budget;
import com.shivam.finance.model.Transaction.Category;
import com.shivam.finance.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BudgetRepository extends JpaRepository<Budget, Long> {
    List<Budget> findByUserAndMonth(User user, String month);
    Optional<Budget> findByUserAndCategoryAndMonth(User user, Category category, String month);
    List<Budget> findByUser(User user);
}
