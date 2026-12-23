package com.route.service.cohort.dto;

import com.route.service.cohort.enums.CohortStatus;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CohortResponse {
    private long id;
    private long courseId;
    private String name;
    private String courseTitle;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer capacity;
    private CohortStatus status;
}
