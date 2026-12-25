package org.test1.route_lms.observer.enrollment;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class EnrollmentNotificationListener {
    @EventListener
    public void onEnrollmentConfirmed(EnrollmentConfirmedEvent event) {
        log.info("Welcome {} to {}, your enrollment created successfully.",event.studentName(),event.cohortName());
    }

}
