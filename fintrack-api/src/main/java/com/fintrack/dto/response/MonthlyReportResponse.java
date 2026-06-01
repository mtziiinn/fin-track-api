package com.fintrack.dto.response;

import com.fintrack.enums.Category;

import java.math.BigDecimal;
import java.util.Map;

public record MonthlyReportResponse(
        int year,
        int month,
        BigDecimal totalIncome,
        BigDecimal totalExpense,
        BigDecimal balance,
        Map<Category, BigDecimal> expensesByCategory,
        Map<Category, BigDecimal> incomesByCategory
) {}
