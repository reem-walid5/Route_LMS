
package com.route.service.course.dto;

import com.route.service.course.enums.CourseLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class UpdateCourseRequest {

    @NotBlank
    @Size(min = 3, max = 150)
    private String title;

    @NotBlank
    private String description;

    @NotNull
    private CourseLevel level;

    private Long prerequisiteId;

    private List<Long> tagIds;
}
