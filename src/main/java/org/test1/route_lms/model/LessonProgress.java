package org.test1.route_lms.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.test1.route_lms.model.EmbeddedIds.LessonProgressId;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(name = "lesson_progress")
public class LessonProgress {
    @EmbeddedId
    private LessonProgressId id;
    @ManyToOne
    @JoinColumns({
            @JoinColumn(
                    name = "student_id",
                    referencedColumnName = "student_id",
                    nullable = false
            ),
            @JoinColumn(
                    name = "cohort_id",
                    referencedColumnName = "cohort_id",
                    nullable = false
            )
    })
    @MapsId("enrollmentId")
    private Enrollment enrollment;
    @ManyToOne
    @JoinColumn(nullable = false)
    @MapsId("lessonId")
    private Lesson  lesson;
    private LocalDateTime completedAt=LocalDateTime.now();
}
