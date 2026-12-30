package org.notification.notificationservice.event;


public record EnrollmentConfirmation(
        String userEmail,
        Long userId,
        String courseTitle,
        String cohortName) implements NotificationEvent {
}
