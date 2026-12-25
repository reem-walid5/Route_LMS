package com.route.service.assignment.dto;

import com.route.service.assignment.enums.LatePolicy;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class CreateAssignmentRequest {

    @NotBlank
    private String title;

    @NotBlank
    private String description;

    @NotNull
    @Positive
    private Integer maxScore;

    @NotNull
    private LocalDateTime dueAt;

    @NotNull
    private LatePolicy latePolicy;

    @Min(0)
    @Max(50)
    private Integer penaltyPercent;
}