package com.route.service.cohort.dto;

import com.route.service.cohort.enums.CohortStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateCohortStatusRequest {

    @NotNull
    private CohortStatus  status;
}
