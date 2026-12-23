package com.route.service.lesson.dto;

import com.route.service.lesson.entity.Lesson;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class LessonDetailsResponse implements Serializable {

    private Long id;
    private String title;
    private String content;
    private Integer orderIndex;
    private Integer durationMinutes;





    public static LessonDetailsResponse from(Lesson lesson) {
        LessonDetailsResponse response = new LessonDetailsResponse();

        response.setId(lesson.getId());
        response.setTitle(lesson.getLessonTitle());
        response.setContent(lesson.getContent());
        response.setOrderIndex(lesson.getOrderIndex());
        response.setDurationMinutes(lesson.getDurationMinutes());

        return response;
    }
}
