package org.test1.route_lms.dto.enrollment;

import lombok.Getter;
import lombok.Setter;
import org.test1.route_lms.enums.EnrollmentStatus;
@Getter
@Setter
public class StudentEnrollmentResponse {
    private Long id;
    private String courseTitle;
    private String cohortName;
    private EnrollmentStatus status;
    private Long progressPercentage;

}
