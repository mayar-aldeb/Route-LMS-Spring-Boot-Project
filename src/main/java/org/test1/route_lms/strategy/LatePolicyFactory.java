package org.test1.route_lms.strategy;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.test1.route_lms.enums.AssignmentLatePolicy;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class LatePolicyFactory {
    private final Map<String, LatePolicyStrategy> strategies ;

    public LatePolicyStrategy getStrategy(AssignmentLatePolicy latePolicy) {
        return strategies.get(latePolicy.name());
    }
}
