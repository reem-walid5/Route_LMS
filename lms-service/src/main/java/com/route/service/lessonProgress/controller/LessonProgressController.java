package com.route.service.lessonProgress.controller;

import com.route.service.lessonProgress.dto.LessonProgressResponse;
import com.route.service.lessonProgress.service.LessonProgressService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/enrollments")
@RequiredArgsConstructor
public class LessonProgressController {

    private final LessonProgressService lessonProgressService;

    @PostMapping("/{id}/lessons/{lessonId}/complete")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<LessonProgressResponse> completeLesson(
            @PathVariable Long id,
            @PathVariable Long lessonId) {

        return ResponseEntity.ok(
                lessonProgressService.completeLesson(id, lessonId)
        );
    }
}