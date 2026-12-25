package com.route.service.submission.strategy;

import com.route.service.assignment.entity.Assignment;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;


@Component("rejectLateStrategy")
public class RejectLateStrategy implements LateSubmissionStrategy{

    @Override
    public Boolean isLate(Assignment assignment) {
        return LocalDateTime.now().isAfter(assignment.getDueAt());
    }

    @Override
    public void validateSubmission(Assignment assignment) {
        if (isLate(assignment)) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "DEADLINE_PASSED"
            );
        }
    }
}
