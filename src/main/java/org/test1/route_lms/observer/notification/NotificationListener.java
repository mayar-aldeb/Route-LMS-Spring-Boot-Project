package org.test1.route_lms.observer.notification;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.test1.route_lms.config.HttpClientProperties;
import org.test1.route_lms.dto.notification.NotificationEvent;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j

public class NotificationListener {
    private final HttpClientProperties httpClientProperties;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final Semaphore semaphore;

    public NotificationListener(HttpClientProperties httpClientProperties, HttpClient httpClient, ObjectMapper objectMapper) {
        this.httpClientProperties = httpClientProperties;
        this.httpClient = httpClient;
        this.objectMapper = objectMapper;
        this.semaphore = new Semaphore(this.httpClientProperties.getConcurrentCalls());
    }
    @TransactionalEventListener
    public void onApplicationEvent(NotificationEvent notificationEvent) {
        if (!semaphore.tryAcquire()) {
            log.warn("Email service concurrency limit reached");
            return;
        }
        String json = objectMapper.writeValueAsString(notificationEvent);
        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8081/internal/notifications"))
                .timeout(Duration.ofSeconds(httpClientProperties.getTimeout()))
                .header("Content-Type", "application/json")
                .header("X-Internal-Key", httpClientProperties.getInternalKey())
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        httpClient.sendAsync(
                        httpRequest,
                        HttpResponse.BodyHandlers.ofString())
                .orTimeout(httpClientProperties.getTimeout(), TimeUnit.SECONDS)
                .whenComplete((response, exception) -> {
                    if (exception != null) {
                        log.warn("Notification service request failed for event  {}: {}",notificationEvent, exception.getMessage());
                        return;
                    }
                    if (response.statusCode() < 200 || response.statusCode() >= 300) {
                        log.warn("Notification failed for event {}. HTTP status: {}",notificationEvent, response.statusCode());                    }
                });
    }
}
