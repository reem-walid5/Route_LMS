package com.route.service.submission.dto;

import com.route.service.submission.enums.SubmissionStatus;

import java.math.BigDecimal;

public record GradeSubmissionResponse(
        Long id,
        Long assignmentId,
        Long studentId,
        BigDecimal score,
        BigDecimal finalScore,
        String feedback,
        SubmissionStatus status
) {
}