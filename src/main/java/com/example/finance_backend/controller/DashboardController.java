package com.example.finance_backend.controller;

import com.example.finance_backend.dto.ApiResponse;
import com.example.finance_backend.dto.DashboardSummaryResponse;
import com.example.finance_backend.dto.TrendPoint;
import com.example.finance_backend.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
@Tag(name = "Dashboard", description = "Aggregated financial summaries and trends (ANALYST + ADMIN)")
@SecurityRequirement(name = "bearerAuth")
public class DashboardController {
    private final DashboardService dashboardService;

    @GetMapping("/summary")
    @Operation(
            summary = "Full dashboard summary",
            description = "Returns total income, total expenses, net balance, category breakdowns, and 5 recent transactions"
    )
    public ResponseEntity<ApiResponse<DashboardSummaryResponse>> getSummary() {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getSummary()));
    }

    @GetMapping("/trends/monthly")
    @Operation(summary = "Monthly income vs expense trends")
    public ResponseEntity<ApiResponse<List<TrendPoint>>> monthlyTrends(
            @Parameter(description = "How many months back to include (default 6, max 24)")
            @RequestParam(defaultValue = "6") int months) {

        if (months < 1 || months > 24) {
            throw new IllegalArgumentException("months must be between 1 and 24");
        }
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getMonthlyTrends(months)));
    }

    @GetMapping("/trends/weekly")
    @Operation(summary = "Weekly income vs expense trends")
    public ResponseEntity<ApiResponse<List<TrendPoint>>> weeklyTrends(
            @Parameter(description = "How many weeks back to include (default 8, max 52)")
            @RequestParam(defaultValue = "8") int weeks) {

        if (weeks < 1 || weeks > 52) {
            throw new IllegalArgumentException("weeks must be between 1 and 52");
        }
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getWeeklyTrends(weeks)));
    }
}
