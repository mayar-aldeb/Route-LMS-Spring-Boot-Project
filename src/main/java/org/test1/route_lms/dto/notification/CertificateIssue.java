package org.test1.route_lms.dto.notification;


public record CertificateIssue(
        String notificationType,
        String userEmail,
        Long userId,
        String courseTitle,
        String verificationCode) implements NotificationEvent {
}
