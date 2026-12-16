package org.test1.route_lms.model.EmbeddedIds;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Embeddable
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentId {
    @Column(name = "student_id")
    private Long studentId;
    @Column(name = "cohort_id")
    private Long cohortId;
}
