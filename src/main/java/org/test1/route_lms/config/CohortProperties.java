package org.test1.route_lms.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@ConfigurationProperties(prefix = "cohort")
@Getter
@Setter
public class CohortProperties {
    private BigDecimal passGrade;
}
