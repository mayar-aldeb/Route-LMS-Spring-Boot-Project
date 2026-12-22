package org.test1.route_lms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class RouteLmsApplication {

     static void main() {
        SpringApplication.run(RouteLmsApplication.class);
    }

}
