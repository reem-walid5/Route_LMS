package com.route.service.dto.course;

import com.route.service.enums.CourseLevel;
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
