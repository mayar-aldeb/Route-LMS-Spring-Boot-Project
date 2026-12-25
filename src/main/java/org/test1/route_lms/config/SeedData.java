package org.test1.route_lms.config;

import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.test1.route_lms.enums.CohortStatus;
import org.test1.route_lms.enums.CourseLevel;
import org.test1.route_lms.enums.UserRole;
import org.test1.route_lms.model.Cohort;
import org.test1.route_lms.model.Course;
import org.test1.route_lms.model.Lesson;
import org.test1.route_lms.model.User;
import org.test1.route_lms.repository.CohortRepo;
import org.test1.route_lms.repository.CourseRepo;
import org.test1.route_lms.repository.LessonRepo;
import org.test1.route_lms.repository.UserRepo;

import java.time.LocalDate;


@Component
@Profile("dev")
@ConditionalOnProperty(
        prefix = "seed",
        name = "enabled",
        havingValue = "true"
)
@RequiredArgsConstructor
public class SeedData {
    private final UserRepo userRepository;
    private final CourseRepo courseRepository;
    private final LessonRepo lessonRepository;
    private final CohortRepo cohortRepository;
    private final PasswordEncoder passwordEncoder;


    @PostConstruct
    public void init() {
        seed();
    }

    @Transactional
    public void seed() {
        if (userRepository.count() > 0) {
            return;
        }
        // 1. Admin
        createUser("System Admin", "admin@lms.com", "Admin1234", UserRole.ADMIN);

        // 2. Instructors
        User instructor1 = createUser("Ahmed Mohamed", "ahmed@lms.com", "Instructor1234", UserRole.INSTRUCTOR);

        User instructor2 = createUser("Mona Ali", "mona@lms.com", "Instructor1234", UserRole.INSTRUCTOR);

        // 3. Students
        createUser("Student One", "student1@lms.com", "Student1234", UserRole.STUDENT);

        createUser("Student Two", "student2@lms.com", "Student1234", UserRole.STUDENT);

        createUser("Student Three", "student3@lms.com", "Student1234", UserRole.STUDENT);

        createUser("Student Four", "student4@lms.com", "Student1234", UserRole.STUDENT);

        createUser("Student Five", "student5@lms.com", "Student1234", UserRole.STUDENT);

        // 4. Courses
        Course java = createCourse("Java Fundamentals", "Learn Java programming, OOP, and collections.", instructor1,CourseLevel.BEGINNER);

        Course spring = createCourse("Spring Boot", "Learn Spring Boot and REST API development.", instructor1,CourseLevel.INTERMEDIATE);

        Course database = createCourse("Database Fundamentals", "Learn relational databases and SQL.", instructor2,CourseLevel.BEGINNER);

        // 5. Lessons
        createLesson(java, "Introduction to Java", "Introduction to Java programming.", 1, 30);

        createLesson(java, "Object Oriented Programming", "Classes, objects, inheritance and polymorphism.", 2, 60);

        createLesson(java, "Java Collections", "Lists, Sets, Maps and their usage.", 3, 45);

        createLesson(spring, "Introduction to Spring", "Introduction to the Spring ecosystem.", 1, 30);

        createLesson(spring, "Spring Boot Basics", "Building applications using Spring Boot.", 2, 60);

        createLesson(spring, "REST APIs", "Building RESTful APIs with Spring Boot.", 3, 60);

        createLesson(database, "Introduction to Databases", "Database concepts and relational models.", 1, 30);

        createLesson(database, "SQL Fundamentals", "SQL queries and database operations.", 2, 45);

        createLesson(database, "Database Relationships", "Primary keys, foreign keys and relationships.", 3, 45);

        // 6. Open Cohort
        Cohort cohort = new Cohort();
        cohort.setCourse(java);
        cohort.setName("Java Fundamentals - Batch 1");
        cohort.setStartDate(LocalDate.now().plusMonths(1));
        cohort.setEndDate(LocalDate.now().plusMonths(4));
        cohort.setCapacity(30);
        cohort.setStatus(CohortStatus.OPEN);
        cohort.setEnrollmentCount(0);

        cohortRepository.save(cohort);
    }

    private User createUser(String fullName, String email, String password, UserRole role) {

        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);

        return userRepository.save(user);
    }

    private Course createCourse(String title, String description, User instructor,CourseLevel level) {
        Course course = new Course();
        course.setTitle(title);
        course.setDescription(description);
        course.setInstructor(instructor);
        course.setCourseLevel(level);

        return courseRepository.save(course);
    }

    private void createLesson(Course course, String title, String content, int orderIndex, int durationMinutes) {
        Lesson lesson = new Lesson();
        lesson.setCourse(course);
        lesson.setTitle(title);
        lesson.setContent(content);
        lesson.setOrderIndex(orderIndex);
        lesson.setDurationMinutes(durationMinutes);

        lessonRepository.save(lesson);
    }


}
