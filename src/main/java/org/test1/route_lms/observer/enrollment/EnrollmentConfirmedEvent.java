package org.test1.route_lms.observer.enrollment;

public record EnrollmentConfirmedEvent (
        String studentName,
        String cohortName
){
}
