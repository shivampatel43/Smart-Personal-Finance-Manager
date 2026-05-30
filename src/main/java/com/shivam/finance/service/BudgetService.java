package com.shivam.finance.service;

import com.shivam.finance.dto.request.BudgetRequest;
import com.shivam.finance.dto.response.BudgetResponse;
import com.shivam.finance.exception.ResourceNotFoundException;
import com.shivam.finance.model.*;
import com.shivam.finance.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final UserRepository userRepository;

    @Transactional
    public BudgetResponse createBudget(String email, BudgetRequest request) {
        User user = getUser(email);

        budgetRepository.findByUserAndCategoryAndMonth(user, request.getCategory(), request.getMonth())
                .ifPresent(b -> { throw new IllegalArgumentException(
                        "Budget already exists for " + request.getCategory() + " in " + request.getMonth()); });

        Budget budget = Budget.builder()
                .user(user)
                .category(request.getCategory())
                .limitAmount(request.getLimitAmount())
                .month(request.getMonth())
                .build();

        return toResponse(budgetRepository.save(budget));
    }

    public List<BudgetResponse> getBudgetsByMonth(String email, String month) {
        User user = getUser(email);
        return budgetRepository.findByUserAndMonth(user, month)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<BudgetResponse> getAllBudgets(String email) {
        User user = getUser(email);
        return budgetRepository.findByUser(user)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public BudgetResponse updateBudget(String email, Long id, BudgetRequest request) {
        User user = getUser(email);
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found"));

        if (!budget.getUser().getId().equals(user.getId())) {
            throw new SecurityException("Access denied");
        }

        budget.setLimitAmount(request.getLimitAmount());
        return toResponse(budgetRepository.save(budget));
    }

    @Transactional
    public void deleteBudget(String email, Long id) {
        User user = getUser(email);
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found"));

        if (!budget.getUser().getId().equals(user.getId())) {
            throw new SecurityException("Access denied");
        }
        budgetRepository.delete(budget);
    }

    private BudgetResponse toResponse(Budget b) {
        return BudgetResponse.builder()
                .id(b.getId())
                .category(b.getCategory())
                .limitAmount(b.getLimitAmount())
                .spentAmount(b.getSpentAmount())
                .remainingAmount(b.getRemainingAmount())
                .month(b.getMonth())
                .overBudget(b.isOverBudget())
                .build();
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
