
package com.route.service.cohort.service;

import com.route.service.assignment.entity.Assignment;
import com.route.service.assignment.repository.AssignmentRepository;
import com.route.service.certificate.entity.Certificate;
import com.route.service.certificate.repository.CertificateRepository;
import com.route.service.cohort.entity.Cohort;
import com.route.service.cohort.enums.CohortStatus;
import com.route.service.cohort.repository.CohortRepository;
import com.route.service.enrollment.entity.Enrollment;
import com.route.service.enrollment.enums.EnrollmentStatus;
import com.route.service.enrollment.repository.EnrollmentRepository;
import com.route.service.grading.GradeCalculator;
import com.route.service.submission.entity.Submission;
import com.route.service.submission.repository.SubmissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CohortClosingService {

    private final CohortRepository cohortRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;
    private final CertificateRepository certificateRepository;

    private final GradeCalculator gradeCalculator = new GradeCalculator();

    @Transactional
    public void closeCohort(Long cohortId) {

        Cohort cohort = cohortRepository.findById(cohortId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cohort not found"
                ));

        if (cohort.getStatus() != CohortStatus.IN_PROGRESS) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only IN_PROGRESS cohorts can be closed"
            );
        }

        List<Assignment> assignments =
                assignmentRepository.findAllByCohort_Id(cohortId);

        List<Enrollment> enrollments =
                enrollmentRepository.findAllByCohort_IdAndStatus(
                        cohortId,
                        EnrollmentStatus.ACTIVE
                );

        for (Enrollment enrollment : enrollments) {

            Long studentId = enrollment.getStudent().getId();

            List<Submission> submissions =
                    submissionRepository
                            .findAllByStudent_IdAndAssignment_Cohort_Id(
                                    studentId,
                                    cohortId
                            );

            BigDecimal finalGrade = gradeCalculator.calculateGrade(
                    assignments,
                    submissions
            );

            enrollment.setFinalGrade(finalGrade);

            if (finalGrade.compareTo(new BigDecimal("60")) >= 0) {

                enrollment.setStatus(EnrollmentStatus.PASSED);

                if (!certificateRepository.existsByStudentIdAndCohortId(
                        studentId, cohortId)) {

                    Certificate certificate = Certificate.builder()
                            .student(enrollment.getStudent())
                            .cohort(cohort)
                            .finalGrade(finalGrade)
                            .verificationCode(UUID.randomUUID().toString())
                            .issuedAt(LocalDateTime.now())
                            .build();

                    certificateRepository.save(certificate);
                }

            } else {
                enrollment.setStatus(EnrollmentStatus.FAILED);
            }

            enrollmentRepository.save(enrollment);
        }

        cohort.setStatus(CohortStatus.COMPLETED);
        cohortRepository.save(cohort);
    }
}
