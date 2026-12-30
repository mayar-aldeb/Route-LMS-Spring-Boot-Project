package org.notification.notificationservice.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.notification.notificationservice.enums.NotificationType;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private Long userId;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private NotificationType notificationType;
    @Column(nullable = false)
    @Lob
    private String message;
    @Column(nullable = false)
    private String title;
    @Column(nullable = false)
    private boolean read = false;
    @Column(nullable = false)
    private LocalDateTime createdAt=LocalDateTime.now();
}
