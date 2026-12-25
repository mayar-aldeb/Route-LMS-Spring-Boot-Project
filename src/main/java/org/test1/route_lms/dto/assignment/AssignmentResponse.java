package org.test1.route_lms.dto.assignment;

import lombok.Getter;
import lombok.Setter;
import org.test1.route_lms.dto.Cohort.CohortResponse;
import org.test1.route_lms.enums.AssignmentLatePolicy;

import java.time.LocalDateTime;
@Setter
@Getter
public class AssignmentResponse {
    private Long id;
    private CohortResponse cohort;
    private String title;
    private String description;
    private Integer maxScore;
    private LocalDateTime dueAt;
    private AssignmentLatePolicy latePolicy;
    private Integer penaltyPercent;
}
