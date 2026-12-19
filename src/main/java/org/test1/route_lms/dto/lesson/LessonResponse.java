package org.test1.route_lms.dto.lesson;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LessonResponse {
    private Long id;
    private String title;
    private String content;
    private Integer orderIndex;
    private Integer durationMinutes;
}
