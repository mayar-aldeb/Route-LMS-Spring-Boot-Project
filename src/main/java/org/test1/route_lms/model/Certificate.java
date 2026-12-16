package org.test1.route_lms.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.test1.route_lms.model.EmbeddedIds.EnrollmentId;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class Certificate {
    @EmbeddedId
    private EnrollmentId id;
    @OneToOne
    @MapsId
    @JoinColumns({
            @JoinColumn(nullable = false,
                    name = "student_id",
                    referencedColumnName = "student_id"
            ),
            @JoinColumn(
                    nullable = false,
                    name = "cohort_id",
                    referencedColumnName = "cohort_id"
            )
    })
    private Enrollment enrollment;
    @Column(nullable = false,unique = true)
    private String verificationCode;
    @JdbcTypeCode(SqlTypes.NUMERIC)
    @Column(nullable = false,precision = 5, scale = 2)
    private Double finalGrade;
    private LocalDateTime issuedAt=LocalDateTime.now();

}
