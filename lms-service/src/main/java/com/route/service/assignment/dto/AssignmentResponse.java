package com.route.service.assignment.dto;

import com.route.service.assignment.enums.LatePolicy;

import java.time.LocalDateTime;

public record AssignmentResponse(
        Long id,
        Long cohortId,
        String title,
        String description,
        Integer maxScore,
        LocalDateTime dueAt,
        LatePolicy latePolicy,
        Integer penaltyPercent
) {
}