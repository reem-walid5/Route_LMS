package com.route.service.submission.strategy;

import com.route.service.assignment.enums.LatePolicy;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LateSubmissionStrategyFactory {

    @Qualifier("rejectLateStrategy")
    private final LateSubmissionStrategy rejectLateStrategy;

    @Qualifier("fixedPenaltyStrategy")
    private final LateSubmissionStrategy fixedPenaltyStrategy;

    public LateSubmissionStrategy getStrategy(LatePolicy latePolicy) {

        return switch (latePolicy) {
            case REJECT_LATE -> rejectLateStrategy;
            case FIXED_PENALTY -> fixedPenaltyStrategy;
        };
    }
}