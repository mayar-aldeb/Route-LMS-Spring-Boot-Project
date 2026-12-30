package org.test1.route_lms.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "http.client")
@Getter
@Setter
public class HttpClientProperties {
    private int timeout;
    private String internalKey;
    private int concurrentCalls;
}
