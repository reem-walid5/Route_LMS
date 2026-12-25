
package com.route.service.submission.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class GradeSubmissionRequest {

    @NotNull
    @DecimalMin("0.00")
    private BigDecimal score;

    @NotBlank
    private String feedback;
}
