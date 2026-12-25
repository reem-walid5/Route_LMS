package com.route.service.lessonProgress.dto;

import java.time.LocalDateTime;

public record LessonProgressResponse(
        Long id,
        Long enrollmentId,
        Long lessonId,
        LocalDateTime completedAt,
        int progressPercentage
) {}
