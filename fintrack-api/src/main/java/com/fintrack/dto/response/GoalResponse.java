package com.fintrack.dto.response;

import com.fintrack.entity.Goal;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record GoalResponse(
        Long id,
        String title,
        String description,
        BigDecimal targetAmount,
        BigDecimal currentAmount,
        double progressPercentage,
        LocalDate deadline,
        Boolean completed,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static GoalResponse from(Goal goal) {
        double progress = 0.0;
        if (goal.getTargetAmount().compareTo(BigDecimal.ZERO) > 0) {
            progress = goal.getCurrentAmount()
                    .divide(goal.getTargetAmount(), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .doubleValue();
        }

        return new GoalResponse(
                goal.getId(),
                goal.getTitle(),
                goal.getDescription(),
                goal.getTargetAmount(),
                goal.getCurrentAmount(),
                Math.min(progress, 100.0),
                goal.getDeadline(),
                goal.getCompleted(),
                goal.getCreatedAt(),
                goal.getUpdatedAt()
        );
    }
}
