package com.example.finance_backend.service;

import com.example.finance_backend.dto.DashboardSummaryResponse;
import com.example.finance_backend.dto.TransactionResponse;
import com.example.finance_backend.dto.TrendPoint;
import com.example.finance_backend.enums.TransactionType;
import com.example.finance_backend.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService{
    private final TransactionRepository transactionRepository;
    private final TransactionServiceImpl transactionService;

    // Summary

    @Override
    @Transactional(readOnly = true)
    public DashboardSummaryResponse getSummary() {
        BigDecimal totalIncome   = transactionRepository.sumByType(TransactionType.INCOME);
        BigDecimal totalExpenses = transactionRepository.sumByType(TransactionType.EXPENSE);
        BigDecimal netBalance    = totalIncome.subtract(totalExpenses);

        Map<String, BigDecimal> incomeByCategory  = buildCategoryMap(TransactionType.INCOME);
        Map<String, BigDecimal> expenseByCategory = buildCategoryMap(TransactionType.EXPENSE);

        List<TransactionResponse> recent = transactionRepository
                .findRecentActivity(PageRequest.of(0, 5))
                .stream()
                .map(transactionService::toResponse)
                .toList();

        return DashboardSummaryResponse.builder()
                .totalIncome(totalIncome)
                .totalExpenses(totalExpenses)
                .netBalance(netBalance)
                .incomeByCategory(incomeByCategory)
                .expenseByCategory(expenseByCategory)
                .recentTransactions(recent)
                .build();
    }

    // Trends

    @Override
    @Transactional(readOnly = true)
    public List<TrendPoint> getMonthlyTrends(int months) {
        LocalDate from = LocalDate.now().withDayOfMonth(1).minusMonths(months - 1L);
        List<Object[]> rows = transactionRepository.monthlyTrends(from);

        // key = "YYYY-MM"
        Map<String, BigDecimal[]> map = new LinkedHashMap<>();
        for (Object[] row : rows) {
            int year  = ((Number) row[0]).intValue();
            int month = ((Number) row[1]).intValue();
            TransactionType type   = TransactionType.valueOf(row[2].toString());
            BigDecimal amount = (BigDecimal) row[3];

            String key = String.format("%04d-%02d", year, month);
            map.computeIfAbsent(key, k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});

            if (type == TransactionType.INCOME)  map.get(key)[0] = amount;
            else                                  map.get(key)[1] = amount;
        }

        return map.entrySet().stream().map(e -> {
            BigDecimal income  = e.getValue()[0];
            BigDecimal expense = e.getValue()[1];
            return TrendPoint.builder()
                    .period(e.getKey())
                    .income(income)
                    .expense(expense)
                    .net(income.subtract(expense))
                    .build();
        }).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrendPoint> getWeeklyTrends(int weeks) {
        LocalDate from = LocalDate.now().minusWeeks(weeks - 1L);
        List<Object[]> rows = transactionRepository.weeklyTrends(from);

        Map<String, BigDecimal[]> map = new LinkedHashMap<>();
        for (Object[] row : rows) {
            String key         = "Week " + ((Number) row[0]).intValue();
            TransactionType type    = TransactionType.valueOf(row[1].toString());
            BigDecimal amount  = (BigDecimal) row[2];

            map.computeIfAbsent(key, k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            if (type == TransactionType.INCOME)  map.get(key)[0] = amount;
            else                                  map.get(key)[1] = amount;
        }

        return map.entrySet().stream().map(e -> {
            BigDecimal income  = e.getValue()[0];
            BigDecimal expense = e.getValue()[1];
            return TrendPoint.builder()
                    .period(e.getKey())
                    .income(income)
                    .expense(expense)
                    .net(income.subtract(expense))
                    .build();
        }).toList();
    }

    // Helpers

    private Map<String, BigDecimal> buildCategoryMap(TransactionType type) {
        Map<String, BigDecimal> result = new LinkedHashMap<>();
        transactionRepository.sumByCategory(type)
                .forEach(row -> result.put(row[0].toString(), (BigDecimal) row[1]));
        return result;
    }
}
