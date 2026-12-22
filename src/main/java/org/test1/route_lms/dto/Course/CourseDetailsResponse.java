package org.test1.route_lms.dto.Course;

import lombok.Getter;
import lombok.Setter;
import org.test1.route_lms.dto.lesson.LessonResponse;
import org.test1.route_lms.enums.CourseLevel;
import org.test1.route_lms.enums.CourseStatus;

import java.io.Serializable;
import java.util.List;
@Getter
@Setter
public class CourseDetailsResponse implements Serializable {
    private String title;
    private String description;
    private CourseLevel courseLevel;
    private CourseStatus status;
    private String instructorName;
    private List<LessonResponse> lessons;
    private List<TagResponse> tags;
}
