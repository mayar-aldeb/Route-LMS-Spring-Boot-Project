package org.test1.route_lms.ServiceImpl;

import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.test1.route_lms.Exception.CourseException;
import org.test1.route_lms.dto.lesson.LessonRequest;
import org.test1.route_lms.dto.lesson.LessonResponse;
import org.test1.route_lms.enums.UserRole;
import org.test1.route_lms.mapper.LessonMapper;
import org.test1.route_lms.model.Course;
import org.test1.route_lms.model.Lesson;
import org.test1.route_lms.model.User;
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
}
