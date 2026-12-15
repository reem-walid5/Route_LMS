package com.route.service.service.course;


import com.route.service.dto.course.CreateCourseRequest;
import com.route.service.entity.Course;
import com.route.service.entity.Tag;
import com.route.service.entity.User;
import com.route.service.repository.CourseRepository;
import com.route.service.repository.TagRepository;
import com.route.service.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final TagRepository tagRepository;

    public CourseService(CourseRepository courseRepository,
                         UserRepository userRepository,
                         TagRepository tagRepository) {
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.tagRepository = tagRepository;
    }


    public Course createCourse(CreateCourseRequest request) {

        if (courseRepository.existsByTitle(request.getTitle())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Course title already exists"
            );
        }

        User instructor = userRepository.findById(request.getInstructorId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Instructor not found"
                ));

        Course course = new Course();
        course.setTitle(request.getTitle());
        course.setInstructor(instructor);
        course.setDescription(request.getDescription());
        course.setLevel(request.getLevel());

        if (request.getPrerequisiteId() != null) {
            Course prerequisite = courseRepository.findById(request.getPrerequisiteId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Prerequisite course not found"
                    ));

            course.setPrerequisite(prerequisite);
        }

        if (request.getTagIds() != null && !request.getTagIds().isEmpty()) {
            List<Tag> tags = tagRepository.findAllById(request.getTagIds());

            if (tags.size() != request.getTagIds().size()) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "One or more tags not found"
                );
            }

            course.setTags(tags);
        }
        return courseRepository.save(course);
    }

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public Course getCourseById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));
    }


}
