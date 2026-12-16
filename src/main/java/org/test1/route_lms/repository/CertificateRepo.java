package org.test1.route_lms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.test1.route_lms.model.Certificate;
import org.test1.route_lms.model.EmbeddedIds.EnrollmentId;

@Repository
public interface CertificateRepo extends JpaRepository<Certificate, EnrollmentId> {
}
