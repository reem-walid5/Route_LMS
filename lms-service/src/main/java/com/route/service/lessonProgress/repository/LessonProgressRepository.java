package com.route.service.lessonProgress.repository;

import com.route.service.lessonProgress.entity.LessonProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LessonProgressRepository extends JpaRepository<LessonProgress, Long> {

    Optional<LessonProgress> findByEnrollment_IdAndLesson_Id(
            Long enrollmentId, Long lessonId);

    long countByEnrollment_Id(Long enrollmentId);
}
