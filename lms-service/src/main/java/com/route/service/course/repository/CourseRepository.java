package com.route.service.course.repository;

import com.route.service.course.entity.Course;
import com.route.service.course.enums.CourseLevel;
import com.route.service.course.enums.CourseStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    Optional<Course> findByTitle(String title);

    boolean existsByTitle(String title);

    boolean existsByTitleAndIdNot(String title, Long id);

    Page<Course> findByStatus(CourseStatus status, Pageable pageable);

    Page<Course> findByStatusAndTitleContainingIgnoreCase(
            CourseStatus status, String title, Pageable pageable);

    Page<Course> findByStatusAndLevel(
            CourseStatus status, CourseLevel level, Pageable pageable);

    Page<Course> findByStatusAndTags_NameIgnoreCase(
            CourseStatus status, String tags, Pageable pageable);

    Page<Course> findByStatusAndLevelAndTitleContainingIgnoreCaseAndTags_NameIgnoreCase(
            CourseStatus status, CourseLevel level, String q, String tag, Pageable pageable);

    Page<Course> findByStatusAndLevelAndTitleContainingIgnoreCase(
            CourseStatus status, CourseLevel level, String q, Pageable pageable);

    Page<Course> findByStatusAndTitleContainingIgnoreCaseAndTags_NameIgnoreCase(
            CourseStatus status, String q, String tag, Pageable pageable);

    Page<Course> findByStatusAndLevelAndTags_NameIgnoreCase(
            CourseStatus status, CourseLevel level, String tag, Pageable pageable);

    @EntityGraph(attributePaths = {
            "instructor",
            "tags",
            "lessons"
    })
    Optional<Course> findWithDetailsById(Long id);
}