package org.notification.notificationservice.event;


public record CertificateIssue(
        String userEmail,
        Long userId,
        String courseTitle,
        String verificationCode) implements NotificationEvent {
}
