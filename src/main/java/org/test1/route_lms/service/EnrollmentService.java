package org.test1.route_lms.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.test1.route_lms.dto.enrollment.StudentEnrollmentResponse;
import org.test1.route_lms.model.Enrollment;

import java.util.List;

@Service
public interface EnrollmentService {

    Enrollment saveEnrollment(Enrollment enrollment);

    void withdrawEnrollment(Long enrollmentId);

    List<StudentEnrollmentResponse> getEnrollments();

    Page<Enrollment> getEnrollments(Pageable pageable,Long cohortId);

    void completeLesson(Long lessonId,Long enrollmentId);




}
