package com.route.service.enrollment.dto;

import com.route.service.enrollment.enums.EnrollmentStatus;
import java.time.LocalDateTime;

public record EnrollmentResponse(
        Long id,
        Long studentId,
        Long cohortId,
        String cohortName,
        EnrollmentStatus status,
        LocalDateTime enrolledAt
) {}