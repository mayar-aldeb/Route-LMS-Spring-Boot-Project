package org.test1.route_lms.service;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.test1.route_lms.dto.Cohort.CohortRequest;
import org.test1.route_lms.dto.Cohort.CohortResponse;
import org.test1.route_lms.dto.enrollment.CohortEnrollmentResponse;
import org.test1.route_lms.dto.enrollment.StudentEnrollmentResponse;
import org.test1.route_lms.model.Cohort;
import org.test1.route_lms.model.Enrollment;

import java.math.BigDecimal;

@Service
public interface CohortService {
    CohortResponse createCohort(CohortRequest cohortRequest);

    void changeCohortStatus(Long cohortId, String cohortStatus);

    void enroll(Long cohortId);

    Cohort getCohort(Long cohortId);

    Page<CohortEnrollmentResponse> getEnrollmentsByCohortId(Long cohortId,int page,int pageSize);

    BigDecimal calculateGrade(Enrollment enrollment);


}
