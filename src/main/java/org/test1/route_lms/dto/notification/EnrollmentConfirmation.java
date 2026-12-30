package org.test1.route_lms.dto.notification;


public record EnrollmentConfirmation(
        String notificationType,
        String userEmail,
        Long userId,
        String courseTitle,
        String cohortName) implements NotificationEvent {
}
