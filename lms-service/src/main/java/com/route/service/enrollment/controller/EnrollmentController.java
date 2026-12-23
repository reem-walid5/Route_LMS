package com.route.service.enrollment.controller;


import com.route.service.enrollment.dto.EnrollmentResponse;
import com.route.service.enrollment.dto.EnrollmentRosterResponse;
import com.route.service.enrollment.service.EnrollmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/v1/cohorts")
@RequiredArgsConstructor
public class EnrollmentController {
    private final EnrollmentService enrollmentService;

    @PostMapping("/{id}/enrollments")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<EnrollmentResponse> enroll(
            @PathVariable Long id) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(enrollmentService.enroll(id));
    }

}
