package com.route.service.submission.repository;

import com.route.service.submission.entity.Submission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    boolean existsByAssignmentIdAndStudentId(Long assignmentId, Long studentId);
    List<Submission> findAllByStudent_IdAndAssignment_Cohort_Id(
            Long studentId,
            Long cohortId
    );

}
