package org.test1.route_lms.repository;

import org.jspecify.annotations.NullMarked;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.test1.route_lms.enums.CourseLevel;
import org.test1.route_lms.enums.CourseStatus;
import org.test1.route_lms.model.Course;

import java.util.Optional;


@Repository
public interface CourseRepo extends JpaRepository<Course, Long> {
    boolean existsByTitle(String title);

    @Query("""
    SELECT c
    FROM Course c
    LEFT JOIN c.tags t
    WHERE c.status = :status
      AND (:courseLevel IS NULL OR c.courseLevel = :courseLevel)
      AND (:tag IS NULL OR LOWER(t.name) LIKE LOWER(CONCAT('%', :tag, '%')))
      AND (:title IS NULL OR LOWER(c.title) LIKE LOWER(CONCAT('%', :title, '%')))
    """)
    Page<Course> findCourses(
            @Param("status") CourseStatus status,
            @Param("courseLevel") CourseLevel courseLevel,
            @Param("tag") String tag,
            @Param("title") String title,
            Pageable pageable
    );


    @Query("""
    SELECT c
    FROM Course c JOIN FETCH c.instructor
    LEFT JOIN FETCH c.prerequisite
    LEFT JOIN FETCH c.tags
    LEFT JOIN FETCH c.lessons l
    WHERE c.id = :id
    order by l.orderIndex
    
    """)
    Optional<Course> findCourseDetailsById(@Param("id") Long id);


}
