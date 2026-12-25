package org.test1.route_lms.dto.submission;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GradeSubmissionRequest {
    @PositiveOrZero
    @NotNull
    private Double score;
    @NotNull
    @NotBlank
    private String feedback;


}
