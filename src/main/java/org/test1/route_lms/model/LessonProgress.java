package org.test1.route_lms.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(name = "lesson_progress")
public class LessonProgress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(nullable = false)
    private Enrollment enrollment;
    @ManyToOne
    @JoinColumn(nullable = false)
    private Lesson  lesson;
    private LocalDateTime completedAt=LocalDateTime.now();
}
