package org.test1.route_lms.mapper;

import org.mapstruct.Mapper;
import org.test1.route_lms.dto.lesson.LessonRequest;
import org.test1.route_lms.dto.lesson.LessonResponse;
import org.test1.route_lms.model.Lesson;

@Mapper(componentModel = "spring")
public interface LessonMapper {
    LessonResponse toLessonResponse(Lesson lesson);
    Lesson toLesson(LessonRequest lessonRequest);
}
