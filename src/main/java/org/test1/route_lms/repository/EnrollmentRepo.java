package org.test1.route_lms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.test1.route_lms.model.EmbeddedIds.EnrollmentId;
import org.test1.route_lms.model.Enrollment;

@Repository
public interface EnrollmentRepo extends JpaRepository<Enrollment, EnrollmentId> {
}
