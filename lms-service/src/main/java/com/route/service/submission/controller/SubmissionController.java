package com.route.service.submission.controller;

import com.route.service.submission.dto.CreateSubmissionRequest;
import com.route.service.submission.dto.SubmissionResponse;
import com.route.service.submission.service.SubmissionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/assignments")
@RequiredArgsConstructor
public class SubmissionController {

    private final SubmissionService submissionService;

    @PostMapping("/{id}/submissions")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<SubmissionResponse> submitAssignment(
            @PathVariable Long id,
            @Valid @RequestBody CreateSubmissionRequest request
    ) {

        SubmissionResponse response =
                submissionService.submitAssignment(id, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


}