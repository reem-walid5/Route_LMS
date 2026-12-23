package com.route.service.course.dto;

import com.route.service.course.enums.CourseLevel;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class CourseListItemResponse {
    private Long id;
    private String title;
    private String description;
    private CourseLevel level;
}
