package org.test1.route_lms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.test1.route_lms.model.CohortReport;

import java.util.List;

public interface CohortReportRepo extends JpaRepository<CohortReport, Long> {
    @Query("""
            select c from CohortReport c
            where c.enrolledCount >= :minEnrollments
            order by c.averageFinalGrade desc
            """)
    List<CohortReport> findAllByMinEnrollment(Long minEnrollments);
}
