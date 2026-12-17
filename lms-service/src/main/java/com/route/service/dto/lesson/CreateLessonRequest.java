package com.route.service.dto.lesson;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateLessonRequest {

    @NotBlank
    private String title;

    @NotBlank
    private String content;

    @NotNull
    @Min(1)
    private Integer orderIndex;

    @NotNull
    @Min(1)
    private Integer durationMinutes;

    @NotNull
    private Long courseId;
}
