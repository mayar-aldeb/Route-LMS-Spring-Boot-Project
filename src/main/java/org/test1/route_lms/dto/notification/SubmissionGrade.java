package org.test1.route_lms.dto.notification;


public record SubmissionGrade(
        String notificationType,
        String userEmail,
        Long userId,
        String assignmentTitle,
        Double finalScore) implements NotificationEvent {
}
