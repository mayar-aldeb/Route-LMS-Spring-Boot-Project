package org.test1.route_lms.serviceImpl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.test1.route_lms.Exception.AssignmentException;
import org.test1.route_lms.dto.assignment.AssignmentRequest;
import org.test1.route_lms.dto.assignment.AssignmentResponse;
import org.test1.route_lms.enums.AssignmentLatePolicy;
import org.test1.route_lms.mapper.AssignmentMapper;
import org.test1.route_lms.model.Assignment;
import org.test1.route_lms.model.Cohort;
import org.test1.route_lms.model.User;
import org.test1.route_lms.repository.AssignmentRepo;
import org.test1.route_lms.service.AssignmentService;
import org.test1.route_lms.service.CohortService;
import org.test1.route_lms.service.UserService;


@Service
@RequiredArgsConstructor
public class AssignmentServiceImpl implements AssignmentService {
    private final AssignmentRepo  assignmentRepo;
    private final AssignmentMapper assignmentMapper;
    private final CohortService cohortService;
    private final UserService userService;
    @Override
    public AssignmentResponse createAssignment(Long cohortId,AssignmentRequest assignmentRequest) {
        if(assignmentRequest.getLatePolicy()== AssignmentLatePolicy.FIXED_PENALTY &&
        assignmentRequest.getPenaltyPercent()==null){
            throw new AssignmentException(HttpStatus.BAD_REQUEST,"Penalty percent not set");
        }
        Assignment assignment=assignmentMapper.toAssignment(assignmentRequest);
        Cohort cohort=cohortService.getCohort(cohortId);
        User instructor= userService.getUserFromAuthentication();
        if(!cohort.getCourse().getInstructor().getId().equals(instructor.getId()))
            throw new AssignmentException(HttpStatus.CONFLICT,"instructor don't match");
        assignment.setCohort(cohort);
        return assignmentMapper.toAssignmentResponse(assignmentRepo.save(assignment));
    }

    @Override
    public Assignment getAssignmentById(Long assignmentId) {
        return assignmentRepo.findById(assignmentId).orElseThrow(() -> new AssignmentException(HttpStatus.NOT_FOUND,"Assignment not found"));
    }


}
