package org.test1.route_lms.strategy;

import org.test1.route_lms.model.Submission;


public interface LatePolicyStrategy {
    Submission applyLatePolicy(Submission submission);
}
