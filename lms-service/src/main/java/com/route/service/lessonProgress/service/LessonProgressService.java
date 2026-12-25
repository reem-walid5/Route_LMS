package com.route.service.lessonProgress.service;

import com.route.service.cohort.enums.CohortStatus;
import com.route.service.enrollment.entity.Enrollment;
import com.route.service.enrollment.enums.EnrollmentStatus;
import com.route.service.enrollment.repository.EnrollmentRepository;
import com.route.service.lesson.entity.Lesson;
import com.route.service.lesson.repository.LessonRepository;
import com.route.service.lessonProgress.dto.LessonProgressResponse;
import com.route.service.lessonProgress.entity.LessonProgress;
import com.route.service.lessonProgress.repository.LessonProgressRepository;
import com.route.service.user.entity.User;
import com.route.service.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;


@Service
@RequiredArgsConstructor
public class LessonProgressService {
    private final LessonProgressRepository lessonProgressRepository;
    private final UserRepository userRepository;
    private final LessonRepository lessonRepository;
    private final EnrollmentRepository enrollmentRepository;

    @Transactional
    public LessonProgressResponse completeLesson(Long enrollmentId, Long lessonId){

        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        User student = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Student not found"));

        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Enrollment not found"));

        if(!enrollment.getStudent().getId().equals(student.getId())){
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "You do not own this enrollment");
        }

        if(enrollment.getStatus() != EnrollmentStatus.ACTIVE){
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "This enrollment is not active");
        }

        if (enrollment.getCohort().getStatus() != CohortStatus.IN_PROGRESS){
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "This enrollment is not in progress"
            );
        }

        Lesson lesson = lessonRepository.findById(lessonId).
                orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Lesson not found"));

        if (!lesson.getCourse().getId().equals(enrollment.getCohort().getCourse().getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Lesson does not belong to this course"
            );
        }

        LessonProgress progress = lessonProgressRepository.findByEnrollment_IdAndLesson_Id(
                enrollmentId , lessonId).orElse(null);

        if (progress == null) {
            progress = new LessonProgress();
            progress.setEnrollment(enrollment);
            progress.setLesson(lesson);
            progress = lessonProgressRepository.save(progress);
        }

        long completedLessons = lessonProgressRepository.countByEnrollment_Id(enrollmentId);
        long totalLessons = lessonRepository.countByCourse_Id(
                enrollment.getCohort().getCourse().getId());

        int percentage = totalLessons == 0 ? 0 :
                (int) Math.round((double) completedLessons / totalLessons * 100);

        return new LessonProgressResponse(
                progress.getId(),
                enrollmentId,
                lessonId,
                progress.getCompletedAt(),
                percentage
        );
    }

}
