package com.route.service.assignment.controller;

import com.route.service.assignment.dto.AssignmentResponse;
import com.route.service.assignment.dto.CreateAssignmentRequest;
import com.route.service.assignment.service.AssignmentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/cohorts")
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentService assignmentService;

    @PostMapping("/{id}/assignments")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<AssignmentResponse> createAssignment(
            @PathVariable Long id,
            @Valid @RequestBody CreateAssignmentRequest request
    ) {

        AssignmentResponse response =
                assignmentService.createAssignment(id, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}