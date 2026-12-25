package org.test1.route_lms.observer.certificate;

import java.time.LocalDateTime;

public record CertificateIssued(String verificationCode,
                                String studentName,
                                String courseTitle,
                                Double finalGrade,
                                LocalDateTime issuedAt) {
}
