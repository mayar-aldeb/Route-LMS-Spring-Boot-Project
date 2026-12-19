package org.test1.route_lms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.test1.route_lms.model.Lesson;

@Repository
public interface LessonRepo extends JpaRepository<Lesson,Long> {
    boolean existsByOrderIndexAndCourseId(Integer orderIndex, Long course_id);
}
