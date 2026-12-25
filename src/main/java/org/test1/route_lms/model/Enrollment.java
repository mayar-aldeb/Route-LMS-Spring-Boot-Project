package org.test1.route_lms.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.test1.route_lms.enums.EnrollmentStatus;

import java.time.LocalDateTime;
import java.util.Set;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Getter
@Setter
public class Enrollment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(nullable = false)
    private User student;
    @ManyToOne
    @JoinColumn(nullable = false)
    private Cohort cohort;
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private EnrollmentStatus status=EnrollmentStatus.ACTIVE;
    @Builder.Default
    private LocalDateTime enrolledAt=LocalDateTime.now();
    @JdbcTypeCode(SqlTypes.NUMERIC)
    @Column(precision = 5, scale = 2)
    private Double finalGrade;
    @OneToMany(mappedBy = "enrollment")
    private Set<LessonProgress> completedLessons;





}
