package com.shivam.finance.repository;

import com.shivam.finance.model.Goal;
import com.shivam.finance.model.Goal.GoalStatus;
import com.shivam.finance.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface GoalRepository extends JpaRepository<Goal, Long> {
    List<Goal> findByUserOrderByCreatedAtDesc(User user);
    List<Goal> findByUserAndStatus(User user, GoalStatus status);
    List<Goal> findByDeadlineBeforeAndStatus(LocalDate date, GoalStatus status);
}
