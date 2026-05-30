package com.shivam.finance.service;

import com.shivam.finance.dto.request.TransactionRequest;
import com.shivam.finance.dto.response.TransactionResponse;
import com.shivam.finance.exception.ResourceNotFoundException;
import com.shivam.finance.model.*;
import com.shivam.finance.model.Transaction.TransactionType;
import com.shivam.finance.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final BudgetRepository budgetRepository;

    @Transactional
    public TransactionResponse addTransaction(String email, TransactionRequest request) {
        User user = getUser(email);

        Transaction tx = Transaction.builder()
                .user(user)
                .amount(request.getAmount())
                .type(request.getType())
                .category(request.getCategory())
                .note(request.getNote())
                .date(request.getDate())
                .build();

        transactionRepository.save(tx);

        // Update budget spent amount if it's an expense
        if (request.getType() == TransactionType.EXPENSE) {
            String month = request.getDate().toString().substring(0, 7);
            Optional<Budget> budgetOpt = budgetRepository
                    .findByUserAndCategoryAndMonth(user, request.getCategory(), month);
            budgetOpt.ifPresent(budget -> {
                budget.setSpentAmount(budget.getSpentAmount().add(request.getAmount()));
                budgetRepository.save(budget);
            });
        }

        return toResponse(tx);
    }

    public Page<TransactionResponse> getTransactions(String email, int page, int size) {
        User user = getUser(email);
        Pageable pageable = PageRequest.of(page, size, Sort.by("date").descending());
        return transactionRepository.findByUserOrderByDateDesc(user, pageable)
                .map(this::toResponse);
    }

    public List<TransactionResponse> getTransactionsByDateRange(
            String email, LocalDate from, LocalDate to) {
        User user = getUser(email);
        return transactionRepository
                .findByUserAndDateBetweenOrderByDateDesc(user, from, to)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public TransactionResponse updateTransaction(String email, Long id, TransactionRequest request) {
        User user = getUser(email);
        Transaction tx = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found: " + id));

        if (!tx.getUser().getId().equals(user.getId())) {
            throw new SecurityException("Access denied");
        }

        tx.setAmount(request.getAmount());
        tx.setType(request.getType());
        tx.setCategory(request.getCategory());
        tx.setNote(request.getNote());
        tx.setDate(request.getDate());

        return toResponse(transactionRepository.save(tx));
    }

    @Transactional
    public void deleteTransaction(String email, Long id) {
        User user = getUser(email);
        Transaction tx = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found: " + id));

        if (!tx.getUser().getId().equals(user.getId())) {
            throw new SecurityException("Access denied");
        }
        transactionRepository.delete(tx);
    }

    private TransactionResponse toResponse(Transaction tx) {
        return TransactionResponse.builder()
                .id(tx.getId())
                .amount(tx.getAmount())
                .type(tx.getType())
                .category(tx.getCategory())
                .note(tx.getNote())
                .date(tx.getDate())
                .createdAt(tx.getCreatedAt())
                .build();
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
