package org.notification.notificationservice.event;

import org.notification.notificationservice.dto.NotificationDetails;
import org.notification.notificationservice.enums.NotificationType;

public class DetailsFactory {
    public static NotificationDetails createNotificationDetails(NotificationEvent notificationEvent) {
        return switch (notificationEvent){
            case EnrollmentConfirmation e ->new NotificationDetails(e.userId(),"Enrollment confirmed", "You are now enrolled in "+ e.courseTitle()+"-"+ e.cohortName(), NotificationType.ENROLLMENT_CONFIRMED, e.userEmail());
            case SubmissionGrade s ->new NotificationDetails(s.userId(),"Submission graded", "Your submission for "+s.assignmentTitle()+" was graded: "+ s.finalScore(), NotificationType.SUBMISSION_GRADED, s.userEmail());
            case CertificateIssue c ->new NotificationDetails(c.userId(),"Certificate issued", "Your certificate for "+c.courseTitle()+" is ready. Verification code: "+c.verificationCode(), NotificationType.CERTIFICATE_ISSUED, c.userEmail());
        };
    }
}
