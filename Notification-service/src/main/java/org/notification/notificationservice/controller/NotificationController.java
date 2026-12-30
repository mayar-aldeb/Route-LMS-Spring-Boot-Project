package org.notification.notificationservice.controller;

import lombok.RequiredArgsConstructor;
import org.notification.notificationservice.event.NotificationEvent;
import org.notification.notificationservice.service.NotificationService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;
    @PostMapping("/notifications")
    public void sendNotification(@RequestBody NotificationEvent notification) {
        notificationService.createNotification(notification);
    }
}
