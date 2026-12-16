package org.test1.route_lms.model.EmbeddedIds;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Embeddable
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
public class LessonProgressId {
    private EnrollmentId enrollmentId;
    private Long lessonId;
}
