package com.shivam.finance.service;

import com.shivam.finance.dto.response.AnalyticsSummary;
import com.shivam.finance.exception.ResourceNotFoundException;
import com.shivam.finance.model.*;
import com.shivam.finance.model.Transaction.TransactionType;
import com.shivam.finance.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    public AnalyticsSummary getMonthlySummary(String email, String month) {
        User user = getUser(email);
        YearMonth ym = YearMonth.parse(month);
        LocalDate from = ym.atDay(1);
        LocalDate to = ym.atEndOfMonth();

        BigDecimal income = transactionRepository.sumByUserAndTypeAndDateBetween(
                user, TransactionType.INCOME, from, to);
        BigDecimal expense = transactionRepository.sumByUserAndTypeAndDateBetween(
                user, TransactionType.EXPENSE, from, to);

        BigDecimal net = income.subtract(expense);
        BigDecimal savingsRate = income.compareTo(BigDecimal.ZERO) > 0
                ? net.divide(income, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;

        List<Object[]> categoryData = transactionRepository.sumExpensesByCategory(user, from, to);
        Map<String, BigDecimal> expenseByCategory = new LinkedHashMap<>();
        for (Object[] row : categoryData) {
            expenseByCategory.put(row[0].toString(), (BigDecimal) row[1]);
        }

        return AnalyticsSummary.builder()
                .month(month)
                .totalIncome(income)
                .totalExpense(expense)
                .netSavings(net)
                .expenseByCategory(expenseByCategory)
                .savingsRate(savingsRate.setScale(2, RoundingMode.HALF_UP))
                .build();
    }

    public List<AnalyticsSummary> getLast6MonthsSummary(String email) {
        YearMonth current = YearMonth.now();
        return java.util.stream.IntStream.range(0, 6)
                .mapToObj(i -> getMonthlySummary(email, current.minusMonths(i).toString()))
                .collect(java.util.stream.Collectors.toList());
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
