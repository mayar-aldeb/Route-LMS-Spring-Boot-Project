package org.test1.route_lms.mapper;

import org.mapstruct.Mapper;
import org.test1.route_lms.dto.assignment.AssignmentRequest;
import org.test1.route_lms.dto.assignment.AssignmentResponse;
import org.test1.route_lms.model.Assignment;

@Mapper(componentModel = "spring")
public interface AssignmentMapper {
    Assignment toAssignment(AssignmentRequest assignmentRequest);
    AssignmentResponse toAssignmentResponse(Assignment assignment);
}
