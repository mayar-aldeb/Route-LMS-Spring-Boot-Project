package org.notification.notificationservice.serviceImpl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.notification.notificationservice.dto.NotificationDetails;
import org.notification.notificationservice.event.DetailsFactory;
import org.notification.notificationservice.event.NotificationEvent;
import org.notification.notificationservice.mapper.NotificationMapper;
import org.notification.notificationservice.model.Notification;
import org.notification.notificationservice.repository.NotificationRepo;
import org.notification.notificationservice.service.EmailService;
import org.notification.notificationservice.service.NotificationService;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {
    private final NotificationMapper notificationMapper;
    private final NotificationRepo notificationRepo;
    private final EmailService emailService;


    @Override
    @Transactional
    public void createNotification(NotificationEvent notificationEvent) {
        NotificationDetails details= DetailsFactory.createNotificationDetails(notificationEvent);
        Notification notification=notificationMapper.toNotification(details);
        System.out.println(notification.getNotificationType());
         notificationRepo.save(notification);
         emailService.sendEmail(details.getUserEmail(), details.getTitle(), details.getMessage());
    }


}
