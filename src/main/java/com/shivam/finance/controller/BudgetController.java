package com.shivam.finance.controller;

import com.shivam.finance.dto.request.BudgetRequest;
import com.shivam.finance.dto.response.*;
import com.shivam.finance.service.BudgetService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/budgets")
@RequiredArgsConstructor
@Tag(name = "Budgets")
@SecurityRequirement(name = "bearerAuth")
public class BudgetController {

    private final BudgetService budgetService;

    @PostMapping
    public ResponseEntity<ApiResponse<BudgetResponse>> create(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody BudgetRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                budgetService.createBudget(user.getUsername(), request), "Budget created"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<BudgetResponse>>> getAll(
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(ApiResponse.success(
                budgetService.getAllBudgets(user.getUsername()), "Budgets fetched"));
    }

    @GetMapping("/month/{month}")
    public ResponseEntity<ApiResponse<List<BudgetResponse>>> getByMonth(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable String month) {
        return ResponseEntity.ok(ApiResponse.success(
                budgetService.getBudgetsByMonth(user.getUsername(), month), "Budgets fetched"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BudgetResponse>> update(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id,
            @Valid @RequestBody BudgetRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                budgetService.updateBudget(user.getUsername(), id, request), "Budget updated"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id) {
        budgetService.deleteBudget(user.getUsername(), id);
        return ResponseEntity.ok(ApiResponse.success(null, "Budget deleted"));
    }
}
