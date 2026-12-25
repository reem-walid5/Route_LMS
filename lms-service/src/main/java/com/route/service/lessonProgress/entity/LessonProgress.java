package com.route.service.lessonProgress.entity;

import com.route.service.enrollment.entity.Enrollment;
import com.route.service.lesson.entity.Lesson;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "LESSON_PROGRESS",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"ENROLLMENT_ID", "LESSON_ID"}
        )
)
@Getter
@Setter
public class LessonProgress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ENROLLMENT_ID", nullable = false)
    private Enrollment enrollment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "LESSON_ID", nullable = false)
    private Lesson lesson;

    @Column(name = "COMPLETED_AT", nullable = false)
    private LocalDateTime completedAt = LocalDateTime.now();
}
