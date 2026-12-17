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

@RequestMapping("/api/v1/lessons")
@RestController
public class LessonController {
    private final LessonService lessonService;
    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    @PostMapping
    public ResponseEntity<Lesson> createLesson(@Valid @RequestBody CreateLessonRequest request) {

        Lesson lesson = lessonService.createLesson(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(lesson);
    }


    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<Lesson>> getLessonsByCourseId(@PathVariable("courseId") Long courseId) {
        return ResponseEntity.status(HttpStatus.OK).body(lessonService.getLessonsByCourseId(courseId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Lesson> updateLesson(@PathVariable Long id, @Valid @RequestBody UpdateLessonRequest request) {
        return ResponseEntity.ok(lessonService.updateLesson(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Lesson> deleteLesson(@PathVariable Long id) {
        lessonService.deleteLesson(id);

        return ResponseEntity.noContent().build();
    }

}
