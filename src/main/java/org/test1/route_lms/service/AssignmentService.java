package org.test1.route_lms.service;

import org.springframework.stereotype.Service;
import org.test1.route_lms.dto.assignment.AssignmentRequest;
import org.test1.route_lms.dto.assignment.AssignmentResponse;
import org.test1.route_lms.model.Assignment;


@Service
public interface AssignmentService {
    AssignmentResponse createAssignment(Long cohortId,AssignmentRequest assignmentRequest);
    Assignment getAssignmentById(Long assignmentId);


}
