package com.route.service.dto.lesson;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LessonDetailsResponse {

    private Long id;
    private String title;
    private String content;
    private Integer orderIndex;
    private Integer durationMinutes;
}
