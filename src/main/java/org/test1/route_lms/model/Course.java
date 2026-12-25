package org.test1.route_lms.model;

import jakarta.persistence.*;
import lombok.*;
import org.test1.route_lms.enums.CourseLevel;
import org.test1.route_lms.enums.CourseStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String title;
    @Lob
    @Column(nullable = false)
    private String description;
    @Enumerated(EnumType.STRING)
    private CourseLevel courseLevel;
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private CourseStatus status= CourseStatus.DRAFT;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private User instructor;
    @ManyToOne(fetch = FetchType.LAZY)
    private Course prerequisite;
    @ManyToMany
    @JoinTable(
            name = "course_tags",
            joinColumns = @JoinColumn(name = "course_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<Tag> tags;
    @OneToMany(mappedBy = "course")
    private List<Lesson> lessons;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
