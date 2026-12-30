package org.notification.notificationservice.event;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        property = "notificationType"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = EnrollmentConfirmation.class, name = "ENROLLMENT_CONFIRMED"),
        @JsonSubTypes.Type(value = CertificateIssue.class, name = "CERTIFICATE_ISSUED"),
        @JsonSubTypes.Type(value = SubmissionGrade.class, name = "SUBMISSION_GRADED")
})
public sealed interface NotificationEvent permits EnrollmentConfirmation, CertificateIssue, SubmissionGrade {
}
