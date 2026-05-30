package com.shivam.finance.controller;

import com.shivam.finance.dto.request.TransactionRequest;
import com.shivam.finance.dto.response.*;
import com.shivam.finance.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
@Tag(name = "Transactions")
@SecurityRequirement(name = "bearerAuth")
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping
    @Operation(summary = "Add a new transaction")
    public ResponseEntity<ApiResponse<TransactionResponse>> add(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody TransactionRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                transactionService.addTransaction(user.getUsername(), request),
                "Transaction added"));
    }

    @GetMapping
    @Operation(summary = "Get transactions (paginated)")
    public ResponseEntity<Page<TransactionResponse>> getAll(
            @AuthenticationPrincipal UserDetails user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(transactionService.getTransactions(user.getUsername(), page, size));
    }

    @GetMapping("/range")
    @Operation(summary = "Get transactions between two dates")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getByRange(
            @AuthenticationPrincipal UserDetails user,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(ApiResponse.success(
                transactionService.getTransactionsByDateRange(user.getUsername(), from, to),
                "Transactions fetched"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a transaction")
    public ResponseEntity<ApiResponse<TransactionResponse>> update(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id,
            @Valid @RequestBody TransactionRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                transactionService.updateTransaction(user.getUsername(), id, request),
                "Transaction updated"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a transaction")
    public ResponseEntity<ApiResponse<Void>> delete(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id) {
        transactionService.deleteTransaction(user.getUsername(), id);
        return ResponseEntity.ok(ApiResponse.success(null, "Transaction deleted"));
    }
}
