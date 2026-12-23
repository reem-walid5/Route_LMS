
package com.route.service.lesson.service;

import com.route.service.lesson.entity.Lesson;
import com.route.service.lesson.dto.CreateLessonRequest;
import com.route.service.lesson.dto.UpdateLessonRequest;
import com.route.service.course.entity.Course;
import com.route.service.lesson.repository.LessonRepository;
import com.route.service.user.entity.User;
import com.route.service.user.enums.UserRole;
import com.route.service.course.repository.CourseRepository;
import com.route.service.user.repository.UserRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class LessonService {

    private final LessonRepository lessonRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    public LessonService(
            LessonRepository lessonRepository,
            CourseRepository courseRepository,
            UserRepository userRepository) {
        this.lessonRepository = lessonRepository;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
    }

    // Create Lesson
    @CacheEvict(value = "courses", key = "#courseId")
    public Lesson createLesson(Long courseId, CreateLessonRequest request) {

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Course not found"));

        checkCourseOwnership(course);

        if (lessonRepository.existsByCourseIdAndOrderIndex(
                courseId, request.getOrderIndex())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A lesson with this order index already exists in this course");
        }

        Lesson lesson = new Lesson();
        lesson.setLessonTitle(request.getTitle());
        lesson.setContent(request.getContent());
        lesson.setOrderIndex(request.getOrderIndex());
        lesson.setDurationMinutes(request.getDurationMinutes());
        lesson.setCourse(course);

        return lessonRepository.save(lesson);
    }

    // Get Lesson By Course Id
    public List<Lesson> getLessonsByCourseId(Long courseId) {

        if (!courseRepository.existsById(courseId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Course not found");
        }

        return lessonRepository.findByCourseIdOrderByOrderIndex(courseId);
    }

    // Update Lesson
    @CacheEvict(value = "courses",allEntries = true)
    public Lesson updateLesson(Long id, UpdateLessonRequest request) {

        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Lesson not found"));

        checkCourseOwnership(lesson.getCourse());

        if (lessonRepository.existsByCourseIdAndOrderIndexAndIdNot(
                lesson.getCourse().getId(), request.getOrderIndex(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A lesson with this order index already exists in this course");
        }

        lesson.setLessonTitle(request.getTitle());
        lesson.setContent(request.getContent());
        lesson.setOrderIndex(request.getOrderIndex());
        lesson.setDurationMinutes(request.getDurationMinutes());

        return lessonRepository.save(lesson);
    }

    // Delete Lesson
    @CacheEvict(value = "courses",allEntries = true)
    public void deleteLesson(Long id) {

        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Lesson not found"));

        checkCourseOwnership(lesson.getCourse());

        lessonRepository.delete(lesson);
    }


    // Check Course Ownership
    private void checkCourseOwnership(Course course) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        if (user.getRole() != UserRole.ADMIN &&
                !course.getInstructor().getId().equals(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to manage this course");
        }
    }
}
