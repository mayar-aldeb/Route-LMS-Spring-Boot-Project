package org.test1.route_lms.serviceImpl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.test1.route_lms.Exception.EnrollmentException;
import org.test1.route_lms.dto.enrollment.StudentEnrollmentResponse;
import org.test1.route_lms.enums.CohortStatus;
import org.test1.route_lms.enums.EnrollmentStatus;
import org.test1.route_lms.model.*;
import org.test1.route_lms.repository.EnrollmentRepo;
import org.test1.route_lms.service.EnrollmentService;
import org.test1.route_lms.service.LessonService;
import org.test1.route_lms.service.UserService;

import java.util.List;

import static java.lang.Math.round;

@Service
@RequiredArgsConstructor
public class EnrollmentServiceImpl implements EnrollmentService {
    private final EnrollmentRepo enrollmentRepo;
    private final UserService userService;
    private final LessonService  lessonService;


    @Override
    public Enrollment saveEnrollment(Enrollment enrollment) {
        return enrollmentRepo.save(enrollment);
    }

    @Override
    @Transactional
    public void withdrawEnrollment(Long enrollmentId) {
        User student = userService.getUserFromAuthentication();
        Enrollment enrollment =enrollmentRepo.findById(enrollmentId)
                .orElseThrow(()-> new EnrollmentException(HttpStatus.NOT_FOUND,"no enrollment assigned"));
        if(!enrollment.getStudent().getId().equals(student.getId())){
            throw new EnrollmentException(HttpStatus.FORBIDDEN,"student not allowed");
        }
        if(enrollment.getStatus()==EnrollmentStatus.WITHDRAWN)
            throw new EnrollmentException(HttpStatus.CONFLICT,"enrollment already withdrawn");
        if(enrollment.getCohort().getStatus() == CohortStatus.COMPLETED)
            throw new EnrollmentException(HttpStatus.CONFLICT,"cohort is completed");
        enrollment.setStatus(EnrollmentStatus.WITHDRAWN);
        enrollment.getCohort().setEnrollmentCount(enrollment.getCohort().getEnrollmentCount()-1);
        enrollmentRepo.save(enrollment);
    }

    @Override
    public List<StudentEnrollmentResponse> getEnrollments() {
        User student = userService.getUserFromAuthentication();
        return student.getEnrollments().stream().map(this::mapToEnrollmentResponse).toList();
    }

    @Override
    public Page<Enrollment> getEnrollments(Pageable pageable, Long cohortId) {
        return enrollmentRepo.findAllByCohortId(cohortId, pageable);
    }

    @Override
    public void completeLesson(Long lessonId, Long enrollmentId) {
        User student = userService.getUserFromAuthentication();
        Enrollment enrollment =enrollmentRepo.findById(enrollmentId)
                .orElseThrow(()-> new EnrollmentException(HttpStatus.NOT_FOUND,"no enrollment assigned"));
        if(!enrollment.getStudent().getId().equals(student.getId()))
            throw new EnrollmentException(HttpStatus.FORBIDDEN,"student not allowed");
        if(enrollment.getStatus()!=EnrollmentStatus.ACTIVE ||
        enrollment.getCohort().getStatus() != CohortStatus.IN_PROGRESS ||
        enrollment.getCohort().getCourse().getLessons()
                .stream().noneMatch(l->l.getId().equals(lessonId))){
            throw new EnrollmentException(HttpStatus.CONFLICT,"something went wrong");
        }
        if(enrollment.getCompletedLessons().stream().anyMatch(l->l.getId().equals(lessonId))){
            return;
        }
       lessonService.createLessonProgress(lessonId,enrollment);
    }

    private StudentEnrollmentResponse mapToEnrollmentResponse(Enrollment enrollment) {
        StudentEnrollmentResponse enrollmentResponse = new StudentEnrollmentResponse();
        Cohort cohort = enrollment.getCohort();
        enrollmentResponse.setCourseTitle(cohort.getCourse().getTitle());
        enrollmentResponse.setCohortName(cohort.getName());
        enrollmentResponse.setStatus(enrollment.getStatus());
        double completedLessons =enrollment.getCompletedLessons().size();
        double totalLessons =cohort.getCourse().getLessons().size();
        long progressPercentage= round((completedLessons/totalLessons)*100);
        enrollmentResponse.setProgressPercentage(progressPercentage);
        return enrollmentResponse;
    }

}
