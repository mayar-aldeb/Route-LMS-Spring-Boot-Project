package org.test1.route_lms.dto.assignment;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.test1.route_lms.enums.AssignmentLatePolicy;

import java.time.LocalDateTime;
@Getter
@Setter
public class AssignmentRequest {
    @NotNull
    @NotBlank
    private String title;
    @NotNull
    @NotBlank
    private String description;
    @NotNull
    @Positive
    private Integer maxScore;
    @NotNull
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dueAt;
    @NotNull
    private AssignmentLatePolicy latePolicy;
    @Min(0)
    @Max(50)
    private Integer penaltyPercent;
}
