package org.test1.route_lms.serviceImpl;

import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.test1.route_lms.Exception.CourseException;
import org.test1.route_lms.Exception.EnrollmentException;
import org.test1.route_lms.dto.lesson.LessonRequest;
import org.test1.route_lms.dto.lesson.LessonResponse;
import org.test1.route_lms.enums.UserRole;
import org.test1.route_lms.mapper.LessonMapper;
import org.test1.route_lms.model.*;
import org.test1.route_lms.repository.LessonProgressRepo;
import org.test1.route_lms.repository.LessonRepo;
import org.test1.route_lms.service.CourseService;
import org.test1.route_lms.service.LessonService;
import org.test1.route_lms.service.UserService;

@Service
@RequiredArgsConstructor
public class LessonServiceImpl  implements LessonService {
    private final LessonRepo lessonRepo;
    private final LessonMapper lessonMapper;
    private final CourseService courseService;
    private final UserService userService;
    private final LessonProgressRepo lessonProgressRepo;

    @Override
    @CacheEvict(cacheNames = "courses", key="#courseId")
    public LessonResponse createLesson(LessonRequest lessonRequest,Long courseId) {
        Course course = courseService.getCourseById(courseId);
        User user = userService.getUserFromAuthentication();
        if(user.getRole() == UserRole.INSTRUCTOR && !user.getId().equals(course.getInstructor().getId()))
            throw new CourseException(HttpStatus.FORBIDDEN,"Instructor can access only it's own courses");
        if(lessonRepo.existsByOrderIndexAndCourseId(lessonRequest.getOrderIndex(),courseId))
            throw new CourseException(HttpStatus.CONFLICT,"Lesson's order index already exists");
        Lesson lesson = lessonMapper.toLesson(lessonRequest);
        lesson.setCourse(course);
        return lessonMapper.toLessonResponse(lessonRepo.save(lesson));
    }



    @Override
    public void createLessonProgress(Long lessonId, Enrollment enrollment) {
        Lesson lesson =lessonRepo.findById(lessonId)
                .orElseThrow(()->new EnrollmentException(HttpStatus.NOT_FOUND,"lesson not found"));
        LessonProgress lessonProgress = new LessonProgress();
        lessonProgress.setLesson(lesson);
        lessonProgress.setEnrollment(enrollment);
        lessonProgressRepo.save(lessonProgress);
    }
}
