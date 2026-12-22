package org.test1.route_lms.mapper;

import org.mapstruct.Mapper;
import org.test1.route_lms.dto.Course.CourseDetailsResponse;
import org.test1.route_lms.dto.Course.CourseRequest;
import org.test1.route_lms.dto.Course.CourseResponse;
import org.test1.route_lms.model.Course;

@Mapper(componentModel = "spring")
public interface CourseMapper {
    Course toCourse(CourseRequest courseRequest);
    CourseResponse toCourseResponse(Course course);
    CourseDetailsResponse toCourseDetailsResponse(Course course);
}
