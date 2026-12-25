package org.test1.route_lms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.test1.route_lms.model.Cohort;

import java.util.Optional;

@Repository
public interface CohortRepo extends JpaRepository<Cohort, Long> {
    @Query("""
             select c
             from Cohort c
             left join c.enrollments
             where c.id = :cohortId
    """)
    Optional<Cohort> findByIdWithEnrollments(Long cohortId);

}
