package org.test1.route_lms.secuirty.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
@Getter
@Setter
public class LoginAttempt {
    private int failedAttempts;
    private LocalDateTime firstFailedAt;
}
