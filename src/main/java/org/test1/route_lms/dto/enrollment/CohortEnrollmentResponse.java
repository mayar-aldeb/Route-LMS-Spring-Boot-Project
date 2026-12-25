package org.test1.route_lms.dto.enrollment;

import lombok.Getter;
import lombok.Setter;
import org.test1.route_lms.enums.EnrollmentStatus;

import java.time.LocalDateTime;
@Getter
@Setter
public class CohortEnrollmentResponse {
    private Long id;
    private EnrollmentStatus status;
    private String studentName;
    private LocalDateTime enrolledAt;
}
