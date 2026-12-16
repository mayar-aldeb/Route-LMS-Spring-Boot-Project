package org.test1.route_lms.secuirty.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "jwt")
@Getter
@Setter
public class JwtProperties {
    private String secretKey;
    private String issuer;
    private long expirationMs;
    private int failedAttempts;
    private int timeBeforeRelogin;

}
