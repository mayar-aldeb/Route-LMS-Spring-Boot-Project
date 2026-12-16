package org.test1.route_lms.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.test1.route_lms.enums.CohortStatus;

import java.time.LocalDate;
@Getter
@Setter
@Entity
public class Cohort {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(nullable = false)
    private Course course;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private LocalDate startDate;
    @Column(nullable = false)
    private LocalDate endDate;
    @Column(nullable = false)
    private Integer capacity;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private CohortStatus status=CohortStatus.OPEN;


}
