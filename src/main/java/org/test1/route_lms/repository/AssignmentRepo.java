package org.test1.route_lms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.test1.route_lms.model.Assignment;

@Repository
public interface AssignmentRepo extends JpaRepository<Assignment, Long> {
}
