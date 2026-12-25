
package com.route.service.submission.service;

import com.route.service.assignment.entity.Assignment;
import com.route.service.assignment.enums.LatePolicy;
import com.route.service.assignment.repository.AssignmentRepository;
import com.route.service.enrollment.enums.EnrollmentStatus;
import com.route.service.enrollment.repository.EnrollmentRepository;
import com.route.service.submission.dto.*;
import com.route.service.submission.entity.Submission;
import com.route.service.submission.repository.SubmissionRepository;
import com.route.service.submission.strategy.LateSubmissionStrategy;
import com.route.service.submission.strategy.LateSubmissionStrategyFactory;
import com.route.service.user.entity.User;
import com.route.service.user.repository.UserRepository;
import com.route.service.submission.enums.SubmissionStatus;


import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class SubmissionService {

    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final LateSubmissionStrategyFactory strategyFactory;



    //Submit assignment
    public SubmissionResponse submitAssignment(
            Long assignmentId,
            CreateSubmissionRequest request
    ) {

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Assignment not found"
                ));

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        User student = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        boolean hasActiveEnrollment =
                enrollmentRepository.existsByStudent_IdAndCohort_IdAndStatus(
                        student.getId(),
                        assignment.getCohort().getId(),
                        EnrollmentStatus.ACTIVE
                );

        if (!hasActiveEnrollment) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You must have an active enrollment in this cohort"
            );
        }

        if (submissionRepository.existsByAssignmentIdAndStudentId(
                assignmentId,
                student.getId()
        )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You have already submitted this assignment"
            );
        }

        LateSubmissionStrategy strategy =
                strategyFactory.getStrategy(assignment.getLatePolicy());

        boolean late = strategy.isLate(assignment);

        strategy.validateSubmission(assignment);
        Submission submission = new Submission();

        submission.setAssignment(assignment);
        submission.setStudent(student);
        submission.setContent(request.getContent());
        submission.setLate(late);

        Submission savedSubmission = submissionRepository.save(submission);

        return new SubmissionResponse(
                savedSubmission.getId(),
                savedSubmission.getAssignment().getId(),
                savedSubmission.getStudent().getId(),
                savedSubmission.getContent(),
                savedSubmission.getSubmittedAt(),
                savedSubmission.isLate(),
                savedSubmission.getStatus()
        );
    }


    //Grade submission
    public GradeSubmissionResponse gradeSubmission(
            Long submissionId,
            GradeSubmissionRequest request) {

        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Submission not found"));

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        User currentUser = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        Long instructorId = submission.getAssignment()
                .getCohort()
                .getCourse()
                .getInstructor()
                .getId();

        if (!instructorId.equals(currentUser.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only the course instructor can grade submissions");
        }

        BigDecimal score = request.getScore();

        BigDecimal maxScore = BigDecimal.valueOf(
                submission.getAssignment().getMaxScore());

        if (score.compareTo(maxScore) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Score cannot exceed maximum score");
        }

        score = score.setScale(2, RoundingMode.HALF_UP);

        BigDecimal finalScore = score;

        if (submission.isLate()
                && submission.getAssignment().getLatePolicy() == LatePolicy.FIXED_PENALTY) {

            Integer penaltyPercent =
                    submission.getAssignment().getPenaltyPercent();

            finalScore = score
                    .multiply(BigDecimal.valueOf(100 - penaltyPercent))
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        }

        submission.setScore(score);
        submission.setFinalScore(finalScore);
        submission.setFeedback(request.getFeedback());
        submission.setStatus(SubmissionStatus.GRADED);

        Submission savedSubmission = submissionRepository.save(submission);

        return new GradeSubmissionResponse(
                savedSubmission.getId(),
                savedSubmission.getAssignment().getId(),
                savedSubmission.getStudent().getId(),
                savedSubmission.getScore(),
                savedSubmission.getFinalScore(),
                savedSubmission.getFeedback(),
                savedSubmission.getStatus()
        );
    }


    //Get Submission Details
    public SubmissionDetailsResponse getSubmissionDetails(Long submissionId) {

        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Submission not found"));

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        User currentUser = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Submission not found"));

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        boolean isStudentOwner = submission.getStudent().getId()
                .equals(currentUser.getId());

        Long instructorId = submission.getAssignment()
                .getCohort()
                .getCourse()
                .getInstructor()
                .getId();

        boolean isCourseInstructor = instructorId.equals(currentUser.getId());

        if (!isAdmin && !isStudentOwner && !isCourseInstructor) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Submission not found");
        }

        return new SubmissionDetailsResponse(
                submission.getId(),
                submission.getAssignment().getId(),
                submission.getStudent().getId(),
                submission.getContent(),
                submission.getSubmittedAt(),
                submission.isLate(),
                submission.getScore(),
                submission.getFinalScore(),
                submission.getFeedback(),
                submission.getStatus()
        );
    }
}
