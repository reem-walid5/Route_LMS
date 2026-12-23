
package com.route.service.enrollment.event;

public record EnrollmentConfirmed(
        Long enrollmentId,
        Long studentId,
        String cohortName
) {}
