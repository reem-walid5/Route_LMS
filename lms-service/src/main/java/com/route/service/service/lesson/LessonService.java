package com.route.service.service.lesson;


import com.route.service.dto.lesson.CreateLessonRequest;
import com.route.service.dto.lesson.UpdateLessonRequest;
import com.route.service.entity.Course;
import com.route.service.entity.Lesson;
import com.route.service.repository.CourseRepository;
import com.route.service.repository.LessonRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;


@Service
public class LessonService {
    private final LessonRepository lessonRepository;
    private final CourseRepository courseRepository;

    public LessonService(LessonRepository lessonRepository, CourseRepository courseRepository) {
        this.lessonRepository = lessonRepository;
        this.courseRepository = courseRepository;
    }

    public Lesson createLesson(CreateLessonRequest request){
        Course course = courseRepository.findById(request.getCourseId()).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Course not found"));
        Lesson lesson = new Lesson();
        lesson.setLessonTitle(request.getTitle());
        lesson.setContent(request.getContent());
        lesson.setCourse(course);
        lesson.setDurationMinutes(request.getDurationMinutes());
        lesson.setOrderIndex(request.getOrderIndex());

        return lessonRepository.save(lesson);

    }



    public List<Lesson> getLessonsByCourseId(Long courseId) {

        if (!courseRepository.existsById(courseId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Course not found"
            );
        }

        return lessonRepository.findByCourseIdOrderByOrderIndex(courseId);
    }


    public Lesson updateLesson(Long id , UpdateLessonRequest request){
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Lesson not found"
                ));
        lesson.setLessonTitle(request.getTitle());
        lesson.setContent(request.getContent());
        lesson.setOrderIndex(request.getOrderIndex());
        lesson.setDurationMinutes(request.getDurationMinutes());

        return lessonRepository.save(lesson);
    }

    public void deleteLesson(Long id){
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Lesson not found"
                ));
        lessonRepository.deleteById(id);
    }
}
