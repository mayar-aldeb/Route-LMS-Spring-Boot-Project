package org.test1.route_lms.strategy;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.test1.route_lms.Exception.AssignmentException;
import org.test1.route_lms.model.Submission;

@Component("REJECT_LATE")
public class RejectLateStrategy implements LatePolicyStrategy {
    @Override
    public Submission applyLatePolicy(Submission submission) {
        throw new AssignmentException(HttpStatus.UNPROCESSABLE_CONTENT,"DEADLINE_PASSED");
    }
}
