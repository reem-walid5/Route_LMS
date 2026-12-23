
package com.route.service.enrollment.listener;

import com.route.service.enrollment.event.EnrollmentConfirmed;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class EnrollmentConfirmedListener {
    @EventListener
    public void handleEnrollmentConfirmed(EnrollmentConfirmed event) {
        log.info(
                "Welcome student {}! You have enrolled in cohort: {}",
                event.studentId(),
                event.cohortName()
        );
    }
}
