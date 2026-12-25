package com.route.service.submission.strategy;

import com.route.service.assignment.entity.Assignment;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;


@Component("fixedPenaltyStrategy")
public class FixedPenaltyStrategy implements LateSubmissionStrategy{
    @Override
    public Boolean isLate(Assignment assignment) {
        return LocalDateTime.now().isAfter(assignment.getDueAt());
    }

    @Override
    public void validateSubmission(Assignment assignment) {

    }
}
