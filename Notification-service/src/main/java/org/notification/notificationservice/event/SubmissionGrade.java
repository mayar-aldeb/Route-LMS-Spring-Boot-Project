package org.notification.notificationservice.event;


public record SubmissionGrade(
        String userEmail,
        Long userId,
        String assignmentTitle,
        Double finalScore) implements NotificationEvent {
}
