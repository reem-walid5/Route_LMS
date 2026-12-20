package com.route.service.controller;


import com.route.service.dto.course.CourseDetailsResponse;
import com.route.service.dto.course.CourseListResponse;
import com.route.service.dto.course.CreateCourseRequest;
import com.route.service.dto.course.UpdateCourseRequest;
import com.route.service.entity.Course;
import com.route.service.enums.CourseLevel;
import com.route.service.service.course.CourseService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/courses")
@Validated
public class CourseController {

    private final CourseService courseService;
    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }


    // create course
    @PostMapping
    public ResponseEntity<Course> createCourse(
           @Valid @RequestBody CreateCourseRequest request) {
        Course course = courseService.createCourse(request);
        return new ResponseEntity<>(course, HttpStatus.CREATED);
    }


    // all courses
    @GetMapping
    public ResponseEntity<CourseListResponse> getAllCourses(
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "newest") String sort,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) CourseLevel level,
            @RequestParam(required = false) String tag
    ) {
        return ResponseEntity.ok(
                courseService.getAllCourses(size, page, sort, q, level, tag)
        );
    }

    // course by id
    @GetMapping("/{id}")
    public ResponseEntity<CourseDetailsResponse> getCourseById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(courseService.getCourseById(id));
    }


    // update course
    @PutMapping("/{id}")
    public ResponseEntity<Course> updateCourse(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCourseRequest request) {

        Course updatedCourse = courseService.updateCourse(id, request);

        return ResponseEntity.ok(updatedCourse);
    }

    // delete course
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {

        courseService.deleteCourse(id);

        return ResponseEntity.noContent().build();
    }

    // publish course
    @PatchMapping("/{id}/publish")
    public ResponseEntity<Course> publishCourse(@PathVariable Long id) {

        Course publishedCourse = courseService.publishCourse(id);

        return ResponseEntity.ok(publishedCourse);
    }

    // archive course
    @PatchMapping("/{id}/archive")
    public ResponseEntity<Course> archiveCourse(@PathVariable Long id) {

        Course archivedCourse = courseService.archiveCourse(id);

        return ResponseEntity.ok(archivedCourse);
    }


}
