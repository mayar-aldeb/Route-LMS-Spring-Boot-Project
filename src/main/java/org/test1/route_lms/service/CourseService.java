package org.test1.route_lms.service;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.test1.route_lms.dto.Course.CourseDetailsResponse;
import org.test1.route_lms.dto.Course.CourseRequest;
import org.test1.route_lms.dto.Course.CourseResponse;
import org.test1.route_lms.dto.Course.UpdateCourseRequest;
import org.test1.route_lms.model.Course;

import java.util.List;

@Service
public interface CourseService {

    CourseResponse createCourse(CourseRequest courseRequest);
    CourseResponse updateCourse(UpdateCourseRequest courseRequest, Long courseId);
    Course getCourseById(Long courseId);
    void publishCourse(Long courseId);
    void archiveCourse(Long courseId);
    Page<CourseResponse> getCourses(String title, String level, String tag, int page, int size, String sort);
    CourseDetailsResponse  getCourseDetails(Long courseId);

}
