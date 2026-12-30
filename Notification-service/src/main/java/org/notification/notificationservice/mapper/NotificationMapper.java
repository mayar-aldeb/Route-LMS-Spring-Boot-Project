package org.notification.notificationservice.mapper;

import org.mapstruct.Mapper;
import org.notification.notificationservice.dto.NotificationDetails;
import org.notification.notificationservice.model.Notification;


@Mapper(componentModel = "spring")
public interface NotificationMapper {
    Notification toNotification(NotificationDetails notificationDetails);
}
