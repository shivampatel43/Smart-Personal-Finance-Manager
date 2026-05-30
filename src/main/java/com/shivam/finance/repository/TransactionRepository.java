package com.shivam.finance.repository;

import com.shivam.finance.model.Transaction;
import com.shivam.finance.model.Transaction.Category;
import com.shivam.finance.model.Transaction.TransactionType;
import com.shivam.finance.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Page<Transaction> findByUserOrderByDateDesc(User user, Pageable pageable);

    List<Transaction> findByUserAndDateBetweenOrderByDateDesc(
            User user, LocalDate from, LocalDate to);

    List<Transaction> findByUserAndTypeAndDateBetween(
            User user, TransactionType type, LocalDate from, LocalDate to);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t " +
           "WHERE t.user = :user AND t.type = :type AND t.date BETWEEN :from AND :to")
    BigDecimal sumByUserAndTypeAndDateBetween(
            @Param("user") User user,
            @Param("type") TransactionType type,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);

    @Query("SELECT t.category, COALESCE(SUM(t.amount), 0) FROM Transaction t " +
           "WHERE t.user = :user AND t.type = 'EXPENSE' AND t.date BETWEEN :from AND :to " +
           "GROUP BY t.category ORDER BY SUM(t.amount) DESC")
    List<Object[]> sumExpensesByCategory(
            @Param("user") User user,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);

    List<Transaction> findByUserAndCategoryAndDateBetween(
            User user, Category category, LocalDate from, LocalDate to);
}
