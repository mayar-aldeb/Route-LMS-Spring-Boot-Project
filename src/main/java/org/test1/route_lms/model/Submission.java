package org.test1.route_lms.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.test1.route_lms.enums.SubmissionStatus;
import org.test1.route_lms.model.EmbeddedIds.SubmissionId;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class Submission {
    @EmbeddedId
    private SubmissionId id;
    @ManyToOne
    @MapsId("studentId")
    private User student;
    @ManyToOne
    @MapsId("assignmentId")
    private Assignment assignment;
    @Lob
    @Column(nullable = false)
    private String content;
    private LocalDateTime submittedAt=LocalDateTime.now();
    @Column(nullable = false)
    private Boolean late;
    @JdbcTypeCode(SqlTypes.NUMERIC)
    @Column(precision = 5, scale = 2)
    private Double score;
    @JdbcTypeCode(SqlTypes.NUMERIC)
    @Column(precision = 5, scale = 2)
    private Double finalScore;
    @Lob
    private String feedback;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SubmissionStatus status=SubmissionStatus.SUBMITTED;
}
