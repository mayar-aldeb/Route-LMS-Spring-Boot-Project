package org.test1.route_lms.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.test1.route_lms.dto.enrollment.StudentEnrollmentResponse;
import org.test1.route_lms.service.EnrollmentService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {
    private final EnrollmentService enrollmentService;

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('STUDENT')")
    public void withdrawEnrollment(@PathVariable Long id){
        enrollmentService.withdrawEnrollment(id);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public List<StudentEnrollmentResponse> getMyEnrollments() {
        return enrollmentService.getEnrollments();
    }

    @PostMapping("/{id}/lessons/{lessonId}/complete")
    @PreAuthorize("hasRole('STUDENT')")
    public void completeEnrollment(@PathVariable Long id, @PathVariable Long lessonId){
        enrollmentService.completeLesson(id, lessonId);
    }

}
