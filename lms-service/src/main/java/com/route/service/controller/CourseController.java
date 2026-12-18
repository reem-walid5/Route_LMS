package com.route.service.controller;


import com.route.service.dto.course.CreateCourseRequest;
import com.route.service.dto.course.UpdateCourseRequest;
import com.route.service.entity.Course;
import com.route.service.service.course.CourseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/courses")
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
    public ResponseEntity<List<Course>> getAllCourses() {
        return ResponseEntity.status(HttpStatus.OK).body(courseService.getAllCourses());
    }


    // course by id
    @GetMapping("/{id}")
    public ResponseEntity<Course> getCourseById(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.OK).body(courseService.getCourseById(id));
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
