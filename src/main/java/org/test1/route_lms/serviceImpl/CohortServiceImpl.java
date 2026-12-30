package org.test1.route_lms.serviceImpl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test1.route_lms.Exception.CohortException;
import org.test1.route_lms.Exception.CourseException;
import org.test1.route_lms.config.CohortProperties;
import org.test1.route_lms.dto.Cohort.CohortReportResponse;
import org.test1.route_lms.dto.Cohort.CohortRequest;
import org.test1.route_lms.dto.Cohort.CohortResponse;
import org.test1.route_lms.dto.Cohort.StudentResponse;
import org.test1.route_lms.dto.enrollment.CohortEnrollmentResponse;
import org.test1.route_lms.dto.notification.CertificateIssue;
import org.test1.route_lms.dto.notification.EnrollmentConfirmation;
import org.test1.route_lms.enums.EnrollmentStatus;
import org.test1.route_lms.enums.UserRole;
import org.test1.route_lms.model.*;
import org.test1.route_lms.observer.certificate.CertificateIssued;
import org.test1.route_lms.observer.enrollment.EnrollmentConfirmedEvent;
import org.test1.route_lms.enums.CohortStatus;
import org.test1.route_lms.enums.CourseStatus;
import org.test1.route_lms.mapper.CohortMapper;
import org.test1.route_lms.model.cohortStatus.CohortStateFactory;
import org.test1.route_lms.repository.CohortRepo;
import org.test1.route_lms.repository.CohortReportRepo;
import org.test1.route_lms.service.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;


@Service
@RequiredArgsConstructor
@Slf4j
public class CohortServiceImpl implements CohortService {
    private final CourseService courseService;
    private final CohortMapper cohortMapper;
    private final CohortRepo cohortRepo;
    private final CohortTransactionService transactionService;
    private final ApplicationEventPublisher publisher;
    private final UserService userService;
    private final EnrollmentService enrollmentService;
    private final CohortProperties cohortProperties;
    private final CertificateService certificateService;
    private final CohortReportRepo cohortReportRepo;


    @Override
    public CohortResponse createCohort(CohortRequest cohortRequest) {
        if(cohortRequest.getEndDate().isBefore(cohortRequest.getStartDate()))
            throw new CohortException(HttpStatus.CONFLICT,"end date should be after start date");
        Course course =courseService.getCourseById(cohortRequest.getCourseId());
        if(course.getStatus()!= CourseStatus.PUBLISHED)
            throw new CohortException(HttpStatus.CONFLICT,"course status should be published");
        Cohort cohort = cohortMapper.mapToCohort(cohortRequest);
        log.info("cohort status:{}, name:{}",cohort.getStatus(),cohort.getName());
        cohort.setCourse(course);
        return cohortMapper.mapToCohortResponse(cohortRepo.save(cohort));
    }

    @Override
    public void changeCohortStatus(Long cohortId, String status) {
        if(status.equalsIgnoreCase("completed"))
            throw new CohortException(HttpStatus.CONFLICT,"status cannot be completed");
        Cohort cohort =cohortRepo.findById(cohortId).orElseThrow(()->new CohortException(HttpStatus.NOT_FOUND,"cohort not found"));
        CohortStatus cohortStatus;
        try {
             cohortStatus = CohortStatus.valueOf(status.toUpperCase());
        }catch (IllegalArgumentException e) {
            throw new CohortException(HttpStatus.CONFLICT,"cohort status should be one of COMPLETED, IN_PROGRESS or CANCELLED");
        }
        CohortStateFactory.setState(cohort,cohortStatus);
        cohortRepo.save(cohort);
    }

    @Override
    @Transactional
    public void enroll(Long cohortId) {
        Enrollment enrollment ;
        try {
           enrollment= transactionService.enrollAttempt(cohortId);
        }catch (ObjectOptimisticLockingFailureException e) {
           enrollment= transactionService.enrollAttempt(cohortId);
        }

        publisher.publishEvent(new EnrollmentConfirmation("ENROLLMENT_CONFIRMED",
                enrollment.getStudent().getEmail(),
                enrollment.getStudent().getId(),
                enrollment.getCohort().getCourse().getTitle(),
                enrollment.getCohort().getName()));
        publisher.publishEvent(
                new EnrollmentConfirmedEvent(
                        enrollment.getStudent().getFullName()
                        ,enrollment.getCohort().getName())
        );

    }

    @Override
    public Cohort getCohort(Long cohortId) {
        return cohortRepo.findById(cohortId).orElseThrow(()->new CohortException(HttpStatus.NOT_FOUND,"cohort not found"));
    }

    @Override
    public Page<CohortEnrollmentResponse> getEnrollmentsByCohortId(Long cohortId,int page,int pageSize) {
        Cohort cohort =cohortRepo.findById(cohortId).orElseThrow(()->new CohortException(HttpStatus.NOT_FOUND,"cohort not found"));
        User user = userService.getUserFromAuthentication();
        if(user.getRole() == UserRole.INSTRUCTOR && !user.getId().equals(cohort.getCourse().getInstructor().getId()))
            throw new CourseException(HttpStatus.FORBIDDEN,"Instructor can access only it's own courses");
        Pageable pageable = PageRequest.of(page,pageSize);
        Page<Enrollment> enrollments = enrollmentService.getEnrollments(pageable,cohortId);
        return enrollments.map(this::mapToEnrollmentResponse);
    }

    @Override
    public BigDecimal calculateGrade(Enrollment enrollment) {
        List<Assignment> assignments =enrollment.getCohort().getAssignments();
        BigDecimal maxScores=BigDecimal.ZERO;
        for(Assignment assignment:assignments){
            maxScores=maxScores.add(BigDecimal.valueOf(assignment.getMaxScore()));
        }
        if (maxScores.compareTo(BigDecimal.ZERO) == 0)
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        User student =enrollment.getStudent();
        List<Submission> submissions = assignments.stream()
                .flatMap(assignment ->assignment.getSubmissions().stream())
                .filter(submission -> submission.getStudent().getId().equals(student.getId()))
                .toList();
        BigDecimal grade = BigDecimal.ZERO;
        for(Submission submission : submissions) {
            if(submission.getFinalScore()==null)
                continue;
            grade=grade.add(BigDecimal.valueOf(submission.getFinalScore()));
        }
        return grade.multiply(BigDecimal.valueOf(100))
                .divide(maxScores,2,RoundingMode.HALF_UP);
    }

    @Override
    @Transactional
    public void closeCohort(Long cohortId) {
        Cohort cohort =cohortRepo.findById(cohortId).orElseThrow(()->new CohortException(HttpStatus.NOT_FOUND,"cohort not found"));
        CohortStateFactory.setState(cohort,CohortStatus.COMPLETED);
        List<Enrollment> enrollments = cohort.getEnrollments().stream()
                .filter(e->e.getStatus() == EnrollmentStatus.ACTIVE).toList();
        for (Enrollment enrollment : enrollments) {
            BigDecimal grade =calculateGrade(enrollment);
            enrollment.setFinalGrade(grade.doubleValue());
            if(grade.compareTo(cohortProperties.getPassGrade()) < 0)
                enrollment.setStatus(EnrollmentStatus.FAILED);
            else {
                enrollment.setStatus(EnrollmentStatus.PASSED);
                Certificate certificate = certificateService.createCertificate(enrollment);
                CertificateIssued certificateIssued =
                        new CertificateIssued(
                                certificate.getVerificationCode()
                                ,enrollment.getStudent().getFullName()
                                ,enrollment.getCohort().getCourse().getTitle()
                                ,certificate.getFinalGrade()
                                ,certificate.getIssuedAt());
                publisher.publishEvent(certificateIssued);
                publisher.publishEvent(new CertificateIssue("CERTIFICATE_ISSUED",
                        enrollment.getStudent().getEmail(),
                        enrollment.getStudent().getId(),
                        enrollment.getCohort().getCourse().getTitle(),
                        certificate.getVerificationCode()
                        ));
            }
        }
    }

    @Override
    public List<StudentResponse> getLeaderboard(Long cohortId) {
        Cohort cohort =cohortRepo.findByIdWithEnrollments(cohortId).orElseThrow(()->new CohortException(HttpStatus.NOT_FOUND,"cohort not found"));
        User user = userService.getUserFromAuthentication();
        if(!user.getId().equals(cohort.getCourse().getInstructor().getId())){
            if(cohort.getEnrollments().stream().noneMatch(e -> e.getStudent().getId().equals(user.getId())))
                throw new CourseException(HttpStatus.FORBIDDEN,"no access to the cohort");
        }
        Comparator<Enrollment> comparator =Comparator
                .comparing(Enrollment::getFinalGrade,
                        Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(enrollment -> enrollment.getStudent().getFullName());
        List<Enrollment> studentEnrollments =cohort.getEnrollments()
                .stream()
                .sorted(comparator)
                .limit(10)
                .toList();
        return studentEnrollments.stream()
                .map(this::mapToStudentResponse)
                .toList();
    }

    @Override
    public List<CohortReportResponse> getCohortReport(Long minEnrollments) {
        return cohortReportRepo.findAllByMinEnrollment(minEnrollments)
                .stream()
                .map(cohortMapper::toCohortReportResponse)
                .toList();
    }

    private StudentResponse mapToStudentResponse(Enrollment enrollment) {
        StudentResponse studentResponse = new StudentResponse();
        studentResponse.setFullName(enrollment.getStudent().getFullName());
        studentResponse.setFinalGrade(enrollment.getFinalGrade());
        return studentResponse;
    }

    private CohortEnrollmentResponse mapToEnrollmentResponse(Enrollment enrollment) {
        CohortEnrollmentResponse response = new CohortEnrollmentResponse();
        response.setStatus(enrollment.getStatus());
        response.setStudentName(enrollment.getStudent().getFullName());
        response.setEnrolledAt(enrollment.getEnrolledAt());
        return response;
    }


}
