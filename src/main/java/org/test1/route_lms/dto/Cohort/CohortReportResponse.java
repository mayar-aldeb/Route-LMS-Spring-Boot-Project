package org.test1.route_lms.dto.Cohort;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CohortReportResponse {
    private Long cohortId;
    private String courseTitle;
    private String cohortName;
    private Long enrolledCount;
    private Long passedCount;
    private BigDecimal averageFinalGrade;
}
