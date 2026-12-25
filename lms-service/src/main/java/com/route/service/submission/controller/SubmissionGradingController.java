package com.route.service.submission.controller;

import com.route.service.submission.dto.GradeSubmissionRequest;
import com.route.service.submission.dto.GradeSubmissionResponse;
import com.route.service.submission.dto.SubmissionDetailsResponse;
import com.route.service.submission.service.SubmissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/submissions")
@RequiredArgsConstructor
public class SubmissionGradingController {

    private final SubmissionService submissionService;

    @PutMapping("/{id}/grade")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<GradeSubmissionResponse> gradeSubmission(
            @PathVariable Long id,
            @Valid @RequestBody GradeSubmissionRequest request) {

        GradeSubmissionResponse response =
                submissionService.gradeSubmission(id, request);

        return ResponseEntity.ok(response);
    }


    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT', 'INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<SubmissionDetailsResponse> getSubmissionDetails(
            @PathVariable Long id) {

        SubmissionDetailsResponse response =
                submissionService.getSubmissionDetails(id);

        return ResponseEntity.ok(response);
    }
}