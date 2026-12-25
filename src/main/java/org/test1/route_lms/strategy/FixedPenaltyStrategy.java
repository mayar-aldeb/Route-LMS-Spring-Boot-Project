package org.test1.route_lms.strategy;

import org.springframework.stereotype.Component;
import org.test1.route_lms.model.Submission;


@Component("FIXED_PENALTY")
public class FixedPenaltyStrategy implements LatePolicyStrategy {
    @Override
    public Submission applyLatePolicy(Submission submission) {
        submission.setLate(true);
        return submission;
    }
}
