package org.test1.route_lms.serviceImpl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test1.route_lms.Exception.CohortException;
import org.test1.route_lms.enums.CohortStatus;
import org.test1.route_lms.enums.EnrollmentStatus;
import org.test1.route_lms.model.Cohort;
import org.test1.route_lms.model.Enrollment;
import org.test1.route_lms.model.User;
import org.test1.route_lms.repository.CohortRepo;
import org.test1.route_lms.service.EnrollmentService;
import org.test1.route_lms.service.UserService;

import java.util.List;
@Service
@RequiredArgsConstructor
public class CohortTransactionService {
    private final CohortRepo cohortRepo;
    private final UserService userService;
    private final EnrollmentService enrollmentService;



    @Transactional
    public Enrollment enrollAttempt(Long cohortId) {
        User student= userService.getUserFromAuthentication();
        Cohort cohort = cohortRepo.findById(cohortId)
                .orElseThrow(()->new CohortException(HttpStatus.NOT_FOUND,"cohort not found"));
        if(cohort.getStatus()!= CohortStatus.OPEN)
            throw new CohortException(HttpStatus.CONFLICT,"COHORT_NOT_OPEN");

        List<Enrollment> cohortEnrollments =cohort.getEnrollments();
        if(cohortEnrollments.stream()
                .anyMatch(enrollment -> enrollment.getStudent().getId().equals(student.getId())))
            throw new CohortException(HttpStatus.CONFLICT,"ALREADY_ENROLLED");

        if(cohort.getCourse().getPrerequisite()!=null){
            Enrollment studentEnrollment = student.getEnrollments().stream()
                    .filter(enrollment ->
                            enrollment.getCohort().getCourse().getId()
                                    .equals(cohort.getCourse().getPrerequisite().getId()))
                    .findFirst()
                    .orElseThrow(()->new CohortException(HttpStatus.UNPROCESSABLE_CONTENT,"PREREQUISITE_NOT_MET"));

            if(studentEnrollment.getStatus()!= EnrollmentStatus.PASSED)
                throw new CohortException(HttpStatus.UNPROCESSABLE_CONTENT,"PREREQUISITE_NOT_MET");
        }
        if(cohort.getEnrollmentCount()>=cohort.getCapacity())
            throw new CohortException(HttpStatus.CONFLICT,"COHORT_FULL");
        cohort.setEnrollmentCount(cohort.getEnrollmentCount()+1);
        Enrollment enrollment =new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCohort(cohort);
        return enrollmentService.saveEnrollment(enrollment);
    }
}
