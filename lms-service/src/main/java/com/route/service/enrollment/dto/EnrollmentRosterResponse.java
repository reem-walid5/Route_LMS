
package com.route.service.enrollment.dto;

import com.route.service.enrollment.enums.EnrollmentStatus;
import java.time.LocalDateTime;

public record EnrollmentRosterResponse(
        Long enrollmentId,
        Long studentId,
        String studentName,
        String studentEmail,
        EnrollmentStatus status,
        LocalDateTime enrolledAt
) {}
