package com.fintrack.service;

import com.fintrack.dto.request.DepositRequest;
import com.fintrack.dto.request.GoalRequest;
import com.fintrack.dto.response.GoalResponse;
import com.fintrack.entity.Goal;
import com.fintrack.entity.User;
import com.fintrack.exception.BusinessException;
import com.fintrack.exception.ResourceNotFoundException;
import com.fintrack.repository.GoalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class GoalService {

    private final GoalRepository goalRepository;

    public Page<GoalResponse> findAll(User user, Pageable pageable) {
        return goalRepository.findAllByUserId(user.getId(), pageable)
                .map(GoalResponse::from);
    }

    public GoalResponse findById(User user, Long id) {
        Goal goal = goalRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Goal", id));
        return GoalResponse.from(goal);
    }

    @Transactional
    public GoalResponse create(User user, GoalRequest request) {
        Goal goal = Goal.builder()
                .title(request.title())
                .description(request.description())
                .targetAmount(request.targetAmount())
                .currentAmount(BigDecimal.ZERO)
                .deadline(request.deadline())
                .completed(false)
                .user(user)
                .build();

        return GoalResponse.from(goalRepository.save(goal));
    }

    @Transactional
    public GoalResponse update(User user, Long id, GoalRequest request) {
        Goal goal = goalRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Goal", id));

        goal.setTitle(request.title());
        goal.setDescription(request.description());
        goal.setTargetAmount(request.targetAmount());
        goal.setDeadline(request.deadline());

        return GoalResponse.from(goalRepository.save(goal));
    }

    @Transactional
    public GoalResponse deposit(User user, Long id, DepositRequest request) {
        Goal goal = goalRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Goal", id));

        if (goal.getCompleted()) {
            throw new BusinessException("Cannot deposit to a completed goal");
        }

        BigDecimal newAmount = goal.getCurrentAmount().add(request.amount());
        goal.setCurrentAmount(newAmount);

        if (newAmount.compareTo(goal.getTargetAmount()) >= 0) {
            goal.setCompleted(true);
        }

        return GoalResponse.from(goalRepository.save(goal));
    }

    @Transactional
    public void delete(User user, Long id) {
        Goal goal = goalRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Goal", id));
        goalRepository.delete(goal);
    }
}
