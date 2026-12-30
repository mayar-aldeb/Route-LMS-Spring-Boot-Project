package org.test1.route_lms.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
public class HttpClientConfig {
    private final HttpClientProperties properties;
    public HttpClientConfig(HttpClientProperties properties) {
        this.properties = properties;
    }
    @Bean(destroyMethod = "close")
    public ExecutorService virtualThreadExecutor() {
        return Executors.newVirtualThreadPerTaskExecutor();
    }

    @Bean
    public HttpClient httpClient(ExecutorService virtualThreadExecutor) {
        return HttpClient.newBuilder()
                .executor(virtualThreadExecutor)
                .connectTimeout(Duration.ofSeconds(properties.getTimeout()))
                .build();
    }
}
