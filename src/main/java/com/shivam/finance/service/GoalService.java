package com.shivam.finance.service;

import com.shivam.finance.dto.request.GoalRequest;
import com.shivam.finance.dto.response.GoalResponse;
import com.shivam.finance.exception.ResourceNotFoundException;
import com.shivam.finance.model.*;
import com.shivam.finance.model.Goal.GoalStatus;
import com.shivam.finance.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GoalService {

    private final GoalRepository goalRepository;
    private final UserRepository userRepository;

    @Transactional
    public GoalResponse createGoal(String email, GoalRequest request) {
        User user = getUser(email);

        Goal goal = Goal.builder()
                .user(user)
                .name(request.getName())
                .targetAmount(request.getTargetAmount())
                .deadline(request.getDeadline())
                .description(request.getDescription())
                .build();

        return toResponse(goalRepository.save(goal));
    }

    public List<GoalResponse> getAllGoals(String email) {
        User user = getUser(email);
        return goalRepository.findByUserOrderByCreatedAtDesc(user)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public GoalResponse deposit(String email, Long id, BigDecimal amount) {
        User user = getUser(email);
        Goal goal = goalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Goal not found"));

        if (!goal.getUser().getId().equals(user.getId())) {
            throw new SecurityException("Access denied");
        }

        goal.setSavedAmount(goal.getSavedAmount().add(amount));

        if (goal.getSavedAmount().compareTo(goal.getTargetAmount()) >= 0) {
            goal.setStatus(GoalStatus.COMPLETED);
        }

        return toResponse(goalRepository.save(goal));
    }

    @Transactional
    public void deleteGoal(String email, Long id) {
        User user = getUser(email);
        Goal goal = goalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Goal not found"));

        if (!goal.getUser().getId().equals(user.getId())) {
            throw new SecurityException("Access denied");
        }
        goalRepository.delete(goal);
    }

    private GoalResponse toResponse(Goal g) {
        return GoalResponse.builder()
                .id(g.getId())
                .name(g.getName())
                .targetAmount(g.getTargetAmount())
                .savedAmount(g.getSavedAmount())
                .progressPercent(g.getProgressPercent())
                .deadline(g.getDeadline())
                .description(g.getDescription())
                .status(g.getStatus())
                .build();
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
