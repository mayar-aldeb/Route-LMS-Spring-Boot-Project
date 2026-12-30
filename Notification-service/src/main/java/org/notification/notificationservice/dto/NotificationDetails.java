package org.notification.notificationservice.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.notification.notificationservice.enums.NotificationType;

@Getter
@Setter
@AllArgsConstructor
public class NotificationDetails {
    Long userId;
    String title;
    String message;
    NotificationType notificationType;
    String userEmail;
}
