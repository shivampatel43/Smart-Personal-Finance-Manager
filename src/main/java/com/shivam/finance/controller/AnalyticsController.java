package com.shivam.finance.controller;

import com.shivam.finance.dto.response.*;
import com.shivam.finance.service.AnalyticsService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics")
@SecurityRequirement(name = "bearerAuth")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/monthly/{month}")
    public ResponseEntity<ApiResponse<AnalyticsSummary>> monthly(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable String month) {
        return ResponseEntity.ok(ApiResponse.success(
                analyticsService.getMonthlySummary(user.getUsername(), month),
                "Monthly summary fetched"));
    }

    @GetMapping("/last6months")
    public ResponseEntity<ApiResponse<List<AnalyticsSummary>>> last6Months(
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(ApiResponse.success(
                analyticsService.getLast6MonthsSummary(user.getUsername()),
                "Last 6 months data fetched"));
    }
}
