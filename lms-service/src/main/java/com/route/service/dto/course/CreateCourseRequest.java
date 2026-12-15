package com.route.service.dto.course;


import com.route.service.enums.CourseLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CreateCourseRequest {

    @NotBlank
    @Size(max = 150)
    private String title;

    private String description;

    @NonNull
    private CourseLevel level;

    @NonNull
    private long instructorId;

    private Long prerequisiteId;

    private List<Long> tagIds;

}
