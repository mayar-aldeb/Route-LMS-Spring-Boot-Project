package org.test1.route_lms.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;

@Entity
@Table(name = "cohort_report_view")
@Getter
@Setter
@NoArgsConstructor
@Immutable
public class CohortReport {
    @Id
    private Long cohortId;
    private String courseTitle;
    private String cohortName;
    private Long enrolledCount;
    private Long passedCount;
    private BigDecimal averageFinalGrade;
}
