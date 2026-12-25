
package com.route.service.grading;

import com.route.service.assignment.entity.Assignment;
import com.route.service.submission.entity.Submission;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GradeCalculatorTest {

    private final GradeCalculator gradeCalculator = new GradeCalculator();

    @Test
    void shouldReturnZeroWhenThereAreNoSubmissions() {

        // Arrange
        Assignment assignment = new Assignment();
        assignment.setMaxScore(100);

        // Act
        BigDecimal result = gradeCalculator.calculateGrade(
                List.of(assignment),
                List.of()
        );

        // Assert
        assertEquals(new BigDecimal("0.00"), result);
    }

    @Test
    void shouldCalculateGradeUsingFinalScoreAfterLatePenalty() {

        // Arrange
        Assignment assignment = new Assignment();
        assignment.setMaxScore(100);

        Submission submission = new Submission();
        submission.setFinalScore(new BigDecimal("64.00"));

        // Act
        BigDecimal result = gradeCalculator.calculateGrade(
                List.of(assignment),
                List.of(submission)
        );

        // Assert
        assertEquals(new BigDecimal("64.00"), result);
    }

    @Test
    void shouldRoundFinalGradeUsingHalfUp() {

        // Arrange
        Assignment assignment = new Assignment();
        assignment.setMaxScore(300);

        Submission submission = new Submission();
        submission.setFinalScore(new BigDecimal("200"));

        // Act
        BigDecimal result = gradeCalculator.calculateGrade(
                List.of(assignment),
                List.of(submission)
        );

        // Assert
        assertEquals(new BigDecimal("66.67"), result);
    }
}
