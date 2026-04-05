package com.example.finance_backend.service;

import com.example.finance_backend.dto.DashboardSummaryResponse;
import com.example.finance_backend.dto.TrendPoint;

import java.util.List;
public interface DashboardService {
    DashboardSummaryResponse getSummary();
    List<TrendPoint> getMonthlyTrends(int months);
    List<TrendPoint> getWeeklyTrends(int weeks);
}
