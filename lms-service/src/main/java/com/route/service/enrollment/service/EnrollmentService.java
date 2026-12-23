package com.route.service.enrollment.service;


import com.route.service.cohort.entity.Cohort;
import com.route.service.cohort.enums.CohortStatus;
import com.route.service.cohort.repository.CohortRepository;
import com.route.service.enrollment.dto.EnrollmentResponse;
import com.route.service.enrollment.dto.EnrollmentRosterResponse;
import com.route.service.enrollment.entity.Enrollment;
import com.route.service.enrollment.enums.EnrollmentStatus;
import com.route.service.enrollment.event.EnrollmentConfirmed;
import com.route.service.enrollment.repository.EnrollmentRepository;
import com.route.service.user.entity.User;
import com.route.service.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EnrollmentService {
    private final EnrollmentRepository enrollmentRepository;
    private final CohortRepository cohortRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher eventPublisher;

    //Enroll
    @Transactional
    public EnrollmentResponse enroll(Long cohortId){
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User student = userRepository.findByEmail(email).orElseThrow(
                ()-> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found with email: " + email
                )
        );

        Cohort cohort = cohortRepository.findById(cohortId).orElseThrow(
                ()-> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cohort not found with id: " + cohortId
                )
        );

        if(cohort.getStatus() != CohortStatus.OPEN){
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cohort status must be OPEN"
            );
        }

        if (enrollmentRepository.existsByStudent_IdAndCohort_Id(
                student.getId(), cohortId)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "ALREADY_ENROLLED");
        }

        if (cohort.getCourse().getPrerequisite() != null &&
                !enrollmentRepository
                        .existsByStudent_IdAndCohort_Course_IdAndStatus(
                                student.getId(),
                                cohort.getCourse().getPrerequisite().getId(),
                                EnrollmentStatus.PASSED)) {

            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "PREREQUISITE_NOT_MET");
        }

        long activeEnrollments =
                enrollmentRepository.countByCohort_IdAndStatus(
                        cohortId, EnrollmentStatus.ACTIVE);

        if (activeEnrollments >= cohort.getCapacity()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "COHORT_FULL");
        }

        Enrollment enrollment = new Enrollment();

        enrollment.setStudent(student);
        enrollment.setCohort(cohort);

        Enrollment saved = enrollmentRepository.save(enrollment);


        eventPublisher.publishEvent(
                new EnrollmentConfirmed(
                        saved.getId(),
                        student.getId(),
                        cohort.getName()
                )
        );


        return new EnrollmentResponse(
                saved.getId(),
                student.getId(),
                cohort.getId(),
                cohort.getName(),
                saved.getStatus(),
                saved.getEnrolledAt()
        );
    }

    //Withdraw
    @Transactional
    public void withdraw(Long enrollmentId) {

        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        User student = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Student not found"));

        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Enrollment not found"));

        if (!enrollment.getStudent().getId().equals(student.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "You cannot withdraw this enrollment");
        }

        if (enrollment.getCohort().getStatus() == CohortStatus.COMPLETED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Cohort is already completed");
        }

        enrollment.setStatus(EnrollmentStatus.WITHDRAWN);
    }

    //Get my enrollments
    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getMyEnrollments() {

        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        User student = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Student not found"));

        return enrollmentRepository.findByStudent_Id(student.getId())
                .stream()
                .map(enrollment -> new EnrollmentResponse(
                        enrollment.getId(),
                        student.getId(),
                        enrollment.getCohort().getId(),
                        enrollment.getCohort().getName(),
                        enrollment.getStatus(),
                        enrollment.getEnrolledAt()
                ))
                .toList();
    }


    @Transactional(readOnly = true)
    public Page<EnrollmentRosterResponse> getCohortRoster(
            Long cohortId, int page, int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination parameters"
            );
        }

        Cohort cohort = cohortRepository.findById(cohortId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cohort not found"
                ));

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        User currentUser = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        boolean isInstructor = cohort.getCourse().getInstructor()
                .getId().equals(currentUser.getId());

        if (!isAdmin && !isInstructor) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to view this cohort roster"
            );
        }

        Pageable pageable = PageRequest.of(page, size);

        return enrollmentRepository.findByCohort_Id(cohortId, pageable)
                .map(enrollment -> new EnrollmentRosterResponse(
                        enrollment.getId(),
                        enrollment.getStudent().getId(),
                        enrollment.getStudent().getFullName(),
                        enrollment.getStudent().getEmail(),
                        enrollment.getStatus(),
                        enrollment.getEnrolledAt()
                ));
    }
}
