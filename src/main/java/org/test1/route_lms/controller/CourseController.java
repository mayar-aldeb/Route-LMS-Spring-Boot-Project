package org.test1.route_lms.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.test1.route_lms.dto.Course.CourseDetailsResponse;
import org.test1.route_lms.dto.Course.CourseRequest;
import org.test1.route_lms.dto.Course.CourseResponse;
import org.test1.route_lms.dto.Course.UpdateCourseRequest;
import org.test1.route_lms.dto.lesson.LessonRequest;
import org.test1.route_lms.dto.lesson.LessonResponse;
import org.test1.route_lms.service.CourseService;
import org.test1.route_lms.service.LessonService;

@RestController
@RequestMapping("/api/v1/courses")
@RequiredArgsConstructor
public class CourseController {
    private final CourseService courseService;
    private final LessonService lessonService;
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public ResponseEntity<CourseResponse> createCourse(@RequestBody @Valid CourseRequest courseRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(courseService.createCourse(courseRequest));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public ResponseEntity<CourseResponse> updateCourse(@PathVariable Long id, @RequestBody @Valid UpdateCourseRequest courseRequest) {
        return ResponseEntity.ok(courseService.updateCourse(courseRequest,id));
    }

    @PostMapping("{id}/lessons")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public ResponseEntity<LessonResponse> addLesson(@PathVariable Long id, @RequestBody @Valid LessonRequest lessonRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(lessonService.createLesson(lessonRequest,id));
    }

    @PatchMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public void publishCourse(@PathVariable Long id) {
        courseService.publishCourse(id);
    }

    @PatchMapping("/{id}/archive")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public void archiveCourse(@PathVariable Long id) {
        courseService.archiveCourse(id);
    }

    @GetMapping
    public ResponseEntity<Page<CourseResponse>> getAllCourses(@RequestParam(required = false) String title,
                                                              @RequestParam(required = false)  String level,
                                                              @RequestParam(required = false)  String tag,
                                                              @RequestParam int page,
                                                              @RequestParam(defaultValue = "10") @Max(50) int size,
                                                              @RequestParam(required = false)  String sort) {
        return ResponseEntity.ok(courseService.getCourses(title, level, tag, page, size, sort));

    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseDetailsResponse> getCourse(@PathVariable Long id) {
        return  ResponseEntity.ok(courseService.getCourseDetails(id));
    }







}
