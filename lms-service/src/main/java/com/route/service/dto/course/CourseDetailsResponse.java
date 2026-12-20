package com.route.service.dto.course;

import com.route.service.dto.lesson.LessonDetailsResponse;
import com.route.service.enums.CourseLevel;
import com.route.service.enums.CourseStatus;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CourseDetailsResponse {

    private Long id;
    private String title;
    private String description;
    private CourseLevel level;
    private CourseStatus status;

    private String instructorName;

    private List<String> tags;

    private List<LessonDetailsResponse> lessons;
}
