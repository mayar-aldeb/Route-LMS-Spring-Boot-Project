package org.test1.route_lms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.test1.route_lms.model.Submission;

@Repository
public interface SubmissionRepo extends JpaRepository<Submission, Long> {
    boolean existsByAssignmentIdAndStudentId(Long assignmentId,Long studentId);

}
