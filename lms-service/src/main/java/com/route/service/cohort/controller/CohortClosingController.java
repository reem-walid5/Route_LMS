package com.route.service.cohort.controller;

import com.route.service.cohort.service.CohortClosingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/cohorts")
@RequiredArgsConstructor
public class CohortClosingController {

    private final CohortClosingService cohortClosingService;

    @PostMapping("/{id}/close")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> closeCohort(@PathVariable Long id) {

        cohortClosingService.closeCohort(id);

        return ResponseEntity.noContent().build();
    }
}