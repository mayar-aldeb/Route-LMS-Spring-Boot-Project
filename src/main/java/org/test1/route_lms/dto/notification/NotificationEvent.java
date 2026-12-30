package org.test1.route_lms.dto.notification;

public sealed interface NotificationEvent permits EnrollmentConfirmation, CertificateIssue, SubmissionGrade {
}
