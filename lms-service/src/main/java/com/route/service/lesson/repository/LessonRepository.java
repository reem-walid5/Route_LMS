package com.route.service.lesson.repository;

import com.route.service.lesson.entity.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository

public interface LessonRepository extends JpaRepository<Lesson, Long> {

    List<Lesson> findByCourseIdOrderByOrderIndex(Long courseId);
    boolean existsByCourseId(Long courseId);
    boolean existsByCourseIdAndOrderIndex(Long courseId, Integer orderIndex);
    boolean existsByCourseIdAndOrderIndexAndIdNot(
            Long courseId,
            Integer orderIndex,
            Long id
    );
    long countByCourse_Id(Long courseId);
}