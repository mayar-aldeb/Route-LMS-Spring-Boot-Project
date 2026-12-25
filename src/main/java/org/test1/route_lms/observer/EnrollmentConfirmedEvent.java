package org.test1.route_lms.observer;

public record EnrollmentConfirmedEvent (
        String studentName,
        String cohortName
){
}
