package com.fintrack.dto.response;

import java.math.BigDecimal;

public record SummaryResponse(
        BigDecimal totalBalance,
        long totalTransactions,
        long activeGoals,
        long completedGoals
) {}
