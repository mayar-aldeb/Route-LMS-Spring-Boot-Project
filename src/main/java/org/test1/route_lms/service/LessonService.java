package org.test1.route_lms.service;

import org.springframework.stereotype.Service;
import org.test1.route_lms.dto.lesson.LessonRequest;
import org.test1.route_lms.dto.lesson.LessonResponse;
import org.test1.route_lms.model.Enrollment;
import org.test1.route_lms.model.Lesson;
import org.test1.route_lms.model.LessonProgress;
import org.test1.route_lms.model.User;

@Service
public interface LessonService {
    LessonResponse createLesson(LessonRequest lessonRequest,Long courseId);

    void createLessonProgress(Long lessonId, Enrollment enrollment);
}
