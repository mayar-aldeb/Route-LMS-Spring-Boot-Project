package org.test1.route_lms.model;

import jakarta.persistence.*;
import lombok.*;
import org.test1.route_lms.enums.CohortStatus;
import org.test1.route_lms.model.cohortStatus.CohortState;
import org.test1.route_lms.model.cohortStatus.CohortStateFactory;
import org.test1.route_lms.model.cohortStatus.OpenState;

import java.time.LocalDate;
import java.util.List;
@Builder
@NoArgsConstructor
@AllArgsConstructor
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
    @Builder.Default
    private CohortStatus status=CohortStatus.OPEN;
    @OneToMany(mappedBy = "cohort")
    private List<Enrollment> enrollments;
    @Transient
    @Builder.Default
    private CohortState cohortState =new OpenState();
    @Version
    private Long version;
    @Column(name ="enrollment_count")
    @Builder.Default
    private Integer enrollmentCount=0;
    @OneToMany(mappedBy = "cohort")
    private List<Assignment> assignments;


    @PostLoad
    private void initializeState() {
        this.cohortState = CohortStateFactory.getStatus(status);
    }





}
