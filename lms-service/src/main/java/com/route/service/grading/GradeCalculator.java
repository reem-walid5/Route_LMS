package com.route.service.grading;

import com.route.service.assignment.entity.Assignment;
import com.route.service.submission.entity.Submission;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class GradeCalculator {

    public BigDecimal calculateGrade(
            List<Assignment> assignments ,
            List<Submission> submissions
    ){
        BigDecimal totalMaxScore = assignments.stream().map(
                assignment -> BigDecimal.valueOf(assignment.getMaxScore())).reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalMaxScore.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal totalFinalScore = submissions.stream()
                .map(submission -> submission.getFinalScore() == null
                        ? BigDecimal.ZERO
                        : submission.getFinalScore())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return totalFinalScore
                .multiply(BigDecimal.valueOf(100))
                .divide(totalMaxScore, 2, RoundingMode.HALF_UP);

    }
}
