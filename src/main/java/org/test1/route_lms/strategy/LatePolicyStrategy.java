package org.test1.route_lms.strategy;

import org.springframework.stereotype.Component;
import org.test1.route_lms.model.Submission;

@Component
public interface LatePolicyStrategy {
    Submission applyLatePolicy(Submission submission);
}
