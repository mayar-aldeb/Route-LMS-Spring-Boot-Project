package org.test1.route_lms.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.test1.route_lms.enums.EnrollmentStatus;
import org.test1.route_lms.model.EmbeddedIds.EnrollmentId;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class Enrollment {
    @EmbeddedId
    private EnrollmentId id;
    @ManyToOne
    @MapsId("studentId")
    @JoinColumn(name = "student_id", nullable = false)
    private User student;
    @ManyToOne
    @MapsId("cohortId")
    @JoinColumn(name = "cohort_id", nullable = false)
    private Cohort cohort;
    @Enumerated(EnumType.STRING)
    private EnrollmentStatus status=EnrollmentStatus.ACTIVE;
    private LocalDateTime enrolledAt=LocalDateTime.now();
    @JdbcTypeCode(SqlTypes.NUMERIC)
    @Column(precision = 5, scale = 2)
    private Double finalGrade;





}
