package org.test1.route_lms.dto.Cohort;


import lombok.Getter;
import lombok.Setter;
import org.test1.route_lms.dto.Course.CourseResponse;
import org.test1.route_lms.enums.CohortStatus;

import java.time.LocalDate;
@Getter
@Setter
public class CohortResponse {
    private Long id;
    private CourseResponse course;
    private String name;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer capacity;
    private CohortStatus status;
}
