package org.test1.route_lms.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.test1.route_lms.enums.AssignmentLatePolicy;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@Setter
public class Assignment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(nullable = false)
    private Cohort cohort;
    @Column(nullable = false)
    private String title;
    @Lob
    @Column(nullable = false)
    private String description;
    @Column(nullable = false)
    private Integer maxScore;
    @Column(nullable = false)
    private LocalDateTime dueAt;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private AssignmentLatePolicy latePolicy;
    private Integer penaltyPercent;
    @OneToMany(mappedBy = "assignment")
    private List<Submission> submissions;

}
