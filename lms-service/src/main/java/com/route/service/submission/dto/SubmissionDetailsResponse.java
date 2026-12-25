package com.route.service.submission.dto;

import com.route.service.submission.enums.SubmissionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SubmissionDetailsResponse(
        Long id,
        Long assignmentId,
        Long studentId,
        String content,
        LocalDateTime submittedAt,
        boolean late,
        BigDecimal score,
        BigDecimal finalScore,
        String feedback,
        SubmissionStatus status
) {
}