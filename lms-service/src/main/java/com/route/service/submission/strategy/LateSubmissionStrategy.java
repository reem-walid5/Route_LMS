package com.route.service.submission.strategy;

import com.route.service.assignment.entity.Assignment;

public interface LateSubmissionStrategy {
    Boolean isLate(Assignment assignment);

    void validateSubmission(Assignment assignment);

}
