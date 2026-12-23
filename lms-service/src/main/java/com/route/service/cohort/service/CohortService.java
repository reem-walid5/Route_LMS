package com.route.service.cohort.service;

import com.route.service.cohort.dto.CohortResponse;
import com.route.service.cohort.dto.CreateCohortRequest;
import com.route.service.cohort.dto.UpdateCohortStatusRequest;
import com.route.service.cohort.entity.Cohort;
import com.route.service.cohort.enums.CohortStatus;
import com.route.service.cohort.repository.CohortRepository;
import com.route.service.course.entity.Course;
import com.route.service.course.enums.CourseStatus;
import com.route.service.course.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class CohortService {

    private final CohortRepository cohortRepository;
    private final CourseRepository courseRepository;

    //Create Cohort
    @Transactional
    public CohortResponse createCohort(CreateCohortRequest request) {

        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Course not found"));

        if (course.getStatus() != CourseStatus.PUBLISHED ||
                !request.getEndDate().isAfter(request.getStartDate())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid course or dates");
        }

        Cohort cohort = new Cohort();
        cohort.setCourse(course);
        cohort.setName(request.getName());
        cohort.setStartDate(request.getStartDate());
        cohort.setEndDate(request.getEndDate());
        cohort.setCapacity(request.getCapacity());
        cohort.setStatus(CohortStatus.OPEN);

        Cohort saved = cohortRepository.save(cohort);

        return new CohortResponse(
                saved.getId(),
                course.getId(),
                course.getTitle(),
                saved.getName(),
                saved.getStartDate(),
                saved.getEndDate(),
                saved.getCapacity(),
                saved.getStatus()
        );
    }

    //Update Status
    @Transactional
    public CohortResponse updateStatus(Long id, UpdateCohortStatusRequest request) {

        Cohort cohort = cohortRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Cohort not found"));

        CohortStatus currentStatus = cohort.getStatus();
        CohortStatus newStatus = request.getStatus();

        if (currentStatus == CohortStatus.OPEN &&
                (newStatus == CohortStatus.IN_PROGRESS ||
                        newStatus == CohortStatus.CANCELLED)) {

            cohort.setStatus(newStatus);

        } else if (currentStatus == CohortStatus.IN_PROGRESS &&
                newStatus == CohortStatus.CANCELLED) {

            cohort.setStatus(newStatus);

        } else {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Invalid status transition");
        }

        return new CohortResponse(
                cohort.getId(),
                cohort.getCourse().getId(),
                cohort.getCourse().getTitle(),
                cohort.getName(),
                cohort.getStartDate(),
                cohort.getEndDate(),
                cohort.getCapacity(),
                cohort.getStatus()
        );
    }
}