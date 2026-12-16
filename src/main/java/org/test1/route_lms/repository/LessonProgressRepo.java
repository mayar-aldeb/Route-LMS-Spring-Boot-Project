package org.test1.route_lms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.test1.route_lms.model.EmbeddedIds.LessonProgressId;
import org.test1.route_lms.model.LessonProgress;

@Repository
public interface LessonProgressRepo extends JpaRepository<LessonProgress, LessonProgressId> {
}
