package com.route.service.assignment.service;

import com.route.service.assignment.dto.AssignmentResponse;
import com.route.service.assignment.dto.CreateAssignmentRequest;
import com.route.service.assignment.entity.Assignment;
import com.route.service.assignment.enums.LatePolicy;
import com.route.service.assignment.repository.AssignmentRepository;
import com.route.service.cohort.entity.Cohort;
import com.route.service.cohort.repository.CohortRepository;
import com.route.service.user.entity.User;
import com.route.service.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;


@Service
@RequiredArgsConstructor
public class AssignmentService {
    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;
    private final CohortRepository cohortRepository;



    //Create Assignment
    public AssignmentResponse createAssignment(Long cohortId,CreateAssignmentRequest request) {
        Cohort cohort = cohortRepository.findById(cohortId).orElseThrow(
                ()-> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Cohort Not Found"
                )
        );

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        User currentUser = userRepository.findByEmail(authentication.getName())
                .orElseThrow(()-> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"
                ));

        Long instructorId = cohort.getCourse().getInstructor().getId();

        if (!instructorId.equals(currentUser.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only the course instructor can create assignments"
            );
        }

        if (request.getLatePolicy() == LatePolicy.FIXED_PENALTY) {

            if (request.getPenaltyPercent() == null
                    || request.getPenaltyPercent() < 0
                    || request.getPenaltyPercent() > 50) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Penalty percentage must be between 0 and 50"
                );
            }
        }

        Assignment assignment = new Assignment();

        assignment.setCohort(cohort);
        assignment.setTitle(request.getTitle());
        assignment.setDescription(request.getDescription());
        assignment.setMaxScore(request.getMaxScore());
        assignment.setDueAt(request.getDueAt());
        assignment.setLatePolicy(request.getLatePolicy());

        if (request.getLatePolicy() == LatePolicy.FIXED_PENALTY) {
            assignment.setPenaltyPercent(request.getPenaltyPercent());
        } else {
            assignment.setPenaltyPercent(null);
        }

        Assignment savedAssignment = assignmentRepository.save(assignment);

        return new AssignmentResponse(
                savedAssignment.getId(),
                savedAssignment.getCohort().getId(),
                savedAssignment.getTitle(),
                savedAssignment.getDescription(),
                savedAssignment.getMaxScore(),
                savedAssignment.getDueAt(),
                savedAssignment.getLatePolicy(),
                savedAssignment.getPenaltyPercent()
        );
    }
}

