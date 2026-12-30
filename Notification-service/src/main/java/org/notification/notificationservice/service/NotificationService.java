package org.notification.notificationservice.service;

import org.notification.notificationservice.event.NotificationEvent;
import org.springframework.stereotype.Service;

@Service
public interface NotificationService {
    void createNotification(NotificationEvent notificationEvent);

}
