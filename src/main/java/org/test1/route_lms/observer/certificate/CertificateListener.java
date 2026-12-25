package org.test1.route_lms.observer.certificate;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.test1.route_lms.observer.enrollment.EnrollmentConfirmedEvent;

@Component
@Slf4j
public class CertificateListener {
    @EventListener
    public void onCertificateIssued(CertificateIssued event) {
        log.info("Certificate issued: code={}, student='{}', course='{}', finalGrade={}, issuedAt={}",
                event.verificationCode(), event.studentName(),
                event.courseTitle(), event.finalGrade(), event.issuedAt());
    }

}
