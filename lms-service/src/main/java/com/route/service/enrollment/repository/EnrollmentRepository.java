package com.route.service.enrollment.repository;

import com.route.service.enrollment.entity.Enrollment;
import com.route.service.enrollment.enums.EnrollmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;


@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment,Long> {
    boolean existsByStudent_IdAndCohort_Id(Long studentId, Long cohortId);

    long countByCohort_IdAndStatus(Long cohortId, EnrollmentStatus status);

    boolean existsByStudent_IdAndCohort_Course_IdAndStatus(
            Long studentId,
            Long courseId,
            EnrollmentStatus status
    );

    List<Enrollment> findByStudent_Id(Long studentId);


    Page<Enrollment> findByCohort_Id(Long cohortId, Pageable pageable);

    boolean existsByStudent_IdAndCohort_IdAndStatus(
            Long studentId,
            Long cohortId,
            EnrollmentStatus status
    );

    List<Enrollment> findAllByCohort_IdAndStatus(
            Long cohortId,
            EnrollmentStatus status
    );
}
