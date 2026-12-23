package com.route.service.cohort.controller;


import com.route.service.cohort.dto.CohortResponse;
import com.route.service.cohort.dto.UpdateCohortStatusRequest;
import com.route.service.cohort.service.CohortService;
import com.route.service.enrollment.dto.EnrollmentRosterResponse;
import com.route.service.enrollment.service.EnrollmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.route.service.cohort.dto.CreateCohortRequest;

@RestController
@RequestMapping("api/v1/admin/cohorts")
@RequiredArgsConstructor
public class CohortController {
    private final CohortService cohortService;
    private final EnrollmentService enrollmentService;


    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CohortResponse> createCohort(
            @Valid @RequestBody CreateCohortRequest request) {

        CohortResponse cohort = cohortService.createCohort(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(cohort);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CohortResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCohortStatusRequest request) {

        return ResponseEntity.ok(cohortService.updateStatus(id, request));
    }

    @GetMapping("/{id}/enrollments")
    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR')")
    public ResponseEntity<Page<EnrollmentRosterResponse>> getCohortRoster(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                enrollmentService.getCohortRoster(id, page, size)
        );
    }

}
