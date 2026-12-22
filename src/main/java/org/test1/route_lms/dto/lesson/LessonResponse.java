package org.test1.route_lms.dto.lesson;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class LessonResponse implements Serializable {
    private Long id;
    private String title;
    private String content;
    private Integer orderIndex;
    private Integer durationMinutes;
}
