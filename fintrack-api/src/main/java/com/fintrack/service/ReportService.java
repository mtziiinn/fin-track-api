package com.fintrack.service;

import com.fintrack.dto.response.MonthlyReportResponse;
import com.fintrack.dto.response.SummaryResponse;
import com.fintrack.entity.User;
import com.fintrack.enums.Category;
import com.fintrack.enums.TransactionType;
import com.fintrack.repository.GoalRepository;
import com.fintrack.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final TransactionRepository transactionRepository;
    private final GoalRepository goalRepository;

    public MonthlyReportResponse getMonthlyReport(User user, int year, int month) {
        BigDecimal totalIncome = transactionRepository
                .sumAmountByUserIdAndTypeAndYearAndMonth(user.getId(), TransactionType.INCOME, year, month);

        BigDecimal totalExpense = transactionRepository
                .sumAmountByUserIdAndTypeAndYearAndMonth(user.getId(), TransactionType.EXPENSE, year, month);

        BigDecimal balance = totalIncome.subtract(totalExpense);

        Map<Category, BigDecimal> expensesByCategory = buildCategoryMap(
                transactionRepository.sumAmountByCategoryAndTypeAndYearAndMonth(
                        user.getId(), TransactionType.EXPENSE, year, month)
        );

        Map<Category, BigDecimal> incomesByCategory = buildCategoryMap(
                transactionRepository.sumAmountByCategoryAndTypeAndYearAndMonth(
                        user.getId(), TransactionType.INCOME, year, month)
        );

        return new MonthlyReportResponse(year, month, totalIncome, totalExpense, balance,
                expensesByCategory, incomesByCategory);
    }

    public SummaryResponse getSummary(User user) {
        BigDecimal totalBalance = transactionRepository.calculateBalanceByUserId(user.getId());
        long totalTransactions = transactionRepository.countByUserId(user.getId());
        long activeGoals = goalRepository.countByUserIdAndCompleted(user.getId(), false);
        long completedGoals = goalRepository.countByUserIdAndCompleted(user.getId(), true);

        return new SummaryResponse(totalBalance, totalTransactions, activeGoals, completedGoals);
    }

    private Map<Category, BigDecimal> buildCategoryMap(List<Object[]> rows) {
        Map<Category, BigDecimal> map = new EnumMap<>(Category.class);
        for (Object[] row : rows) {
            Category category = (Category) row[0];
            BigDecimal amount = (BigDecimal) row[1];
            map.put(category, amount);
        }
        return map;
    }
}
