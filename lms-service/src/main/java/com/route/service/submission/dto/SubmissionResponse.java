package com.route.service.submission.dto;

import com.route.service.submission.enums.SubmissionStatus;

import java.time.LocalDateTime;

public record SubmissionResponse(
        Long id,
        Long assignmentId,
        Long studentId,
        String content,
        LocalDateTime submittedAt,
        boolean late,
        SubmissionStatus status
) {
}