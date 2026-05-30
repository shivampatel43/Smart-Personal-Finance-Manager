package com.shivam.finance.controller;

import com.shivam.finance.dto.request.GoalRequest;
import com.shivam.finance.dto.response.*;
import com.shivam.finance.service.GoalService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/goals")
@RequiredArgsConstructor
@Tag(name = "Goals")
@SecurityRequirement(name = "bearerAuth")
public class GoalController {

    private final GoalService goalService;

    @PostMapping
    public ResponseEntity<ApiResponse<GoalResponse>> create(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody GoalRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                goalService.createGoal(user.getUsername(), request), "Goal created"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<GoalResponse>>> getAll(
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(ApiResponse.success(
                goalService.getAllGoals(user.getUsername()), "Goals fetched"));
    }

    @PostMapping("/{id}/deposit")
    public ResponseEntity<ApiResponse<GoalResponse>> deposit(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id,
            @RequestParam BigDecimal amount) {
        return ResponseEntity.ok(ApiResponse.success(
                goalService.deposit(user.getUsername(), id, amount), "Deposit added"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id) {
        goalService.deleteGoal(user.getUsername(), id);
        return ResponseEntity.ok(ApiResponse.success(null, "Goal deleted"));
    }
}
