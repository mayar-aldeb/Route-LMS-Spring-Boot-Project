package org.test1.route_lms.dto.Course;

import lombok.Getter;
import lombok.Setter;
import org.test1.route_lms.dto.user.UserResponse;
import org.test1.route_lms.enums.CourseLevel;
import org.test1.route_lms.enums.CourseStatus;

import java.util.List;
@Getter
@Setter
public class CourseResponse {
    private String title;
    private String description;
    private CourseLevel courseLevel;
    private CourseStatus status;
    private UserResponse instructor;
    private List<String> tagNames;
}
