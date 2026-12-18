
package com.route.service.controller;

import com.route.service.dto.lesson.CreateLessonRequest;
import com.route.service.dto.lesson.UpdateLessonRequest;
import com.route.service.entity.Lesson;
import com.route.service.service.lesson.LessonService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class LessonController {

    private final LessonService lessonService;

    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    @PostMapping("/courses/{courseId}/lessons")
    public ResponseEntity<Lesson> createLesson(
            @PathVariable Long courseId,
            @Valid @RequestBody CreateLessonRequest request) {

        Lesson lesson = lessonService.createLesson(courseId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(lesson);
    }

    @GetMapping("/courses/{courseId}/lessons")
    public ResponseEntity<List<Lesson>> getLessonsByCourseId(
            @PathVariable Long courseId) {

        return ResponseEntity.ok(
                lessonService.getLessonsByCourseId(courseId)
        );
    }

    @PutMapping("/lessons/{id}")
    public ResponseEntity<Lesson> updateLesson(
            @PathVariable Long id,
            @Valid @RequestBody UpdateLessonRequest request) {

        return ResponseEntity.ok(
                lessonService.updateLesson(id, request)
        );
    }

    @DeleteMapping("/lessons/{id}")
    public ResponseEntity<Void> deleteLesson(@PathVariable Long id) {

        lessonService.deleteLesson(id);

        return ResponseEntity.noContent().build();
    }
}
