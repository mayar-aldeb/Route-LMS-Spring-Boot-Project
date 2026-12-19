package org.test1.route_lms.dto.Course;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.test1.route_lms.enums.CourseLevel;

import java.util.List;
@Getter
@Setter
public class CourseRequest {
    @NotNull
    @NotBlank
    @Size(min = 3, max = 150)
    private String title;
    @NotNull
    @NotBlank
    private String description;
    @NotNull
    private CourseLevel courseLevel;
    private Long instructorId;
    private List<String> tagNames;
}
