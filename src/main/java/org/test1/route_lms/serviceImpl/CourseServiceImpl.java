package org.test1.route_lms.serviceImpl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.test1.route_lms.Exception.CourseException;
import org.test1.route_lms.dto.Course.CourseDetailsResponse;
import org.test1.route_lms.dto.Course.CourseRequest;
import org.test1.route_lms.dto.Course.CourseResponse;
import org.test1.route_lms.dto.Course.UpdateCourseRequest;
import org.test1.route_lms.enums.CourseLevel;
import org.test1.route_lms.enums.CourseStatus;
import org.test1.route_lms.enums.UserRole;
import org.test1.route_lms.mapper.CourseMapper;
import org.test1.route_lms.model.Course;
import org.test1.route_lms.model.Tag;
import org.test1.route_lms.model.User;
import org.test1.route_lms.repository.CourseRepo;
import org.test1.route_lms.repository.TagRepo;
import org.test1.route_lms.service.CourseService;
import org.test1.route_lms.service.UserService;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class CourseServiceImpl implements CourseService {
    private  final CourseRepo courseRepo;
    private final CourseMapper courseMapper;
    private final TagRepo tagRepo;
    private final UserService userService;

    private Set<Tag> setTags(List<String> tagNames){
        Set<Tag> tags = new HashSet<>();
        for(String tagName : tagNames){
            Tag tag=tagRepo.findByName(tagName.toLowerCase())
                    .orElseGet(()->tagRepo.save(new Tag(tagName.toLowerCase())));
            tags.add(tag);
        }
        return tags;
    }

    @Override
    @Transactional
    public CourseResponse createCourse(CourseRequest courseRequest) {
        if(courseRepo.existsByTitle(courseRequest.getTitle()))
            throw new CourseException(HttpStatus.CONFLICT,"course with title "+courseRequest.getTitle()+" already exists");
        Course course = courseMapper.toCourse(courseRequest);
        course.setTags(setTags(courseRequest.getTagNames()));
        log.info("Transaction active: {}",
                TransactionSynchronizationManager.isActualTransactionActive());
        User user = userService.getUserFromAuthentication();
        if(user.getRole()== UserRole.INSTRUCTOR)
            course.setInstructor(user);
        else{
            if(courseRequest.getInstructorId()==null)
                throw new CourseException(HttpStatus.CONFLICT,"you must set instructor");
            User instructor = userService.getUserById(courseRequest.getInstructorId());
            if(instructor.getRole()!= UserRole.INSTRUCTOR)
                throw new CourseException(HttpStatus.CONFLICT,"you must set user with role instructor");
            course.setInstructor(instructor);
        }
        course.setCreatedAt(LocalDateTime.now());
        return courseMapper.toCourseResponse(courseRepo.save(course));
    }

    @Override
    @CacheEvict(cacheNames = "courses", key="#courseId")
    public CourseResponse updateCourse(UpdateCourseRequest courseRequest, Long courseId) {
        Course course =getCourseById(courseId);
        if(course.getStatus()== CourseStatus.ARCHIVED)
            throw new CourseException(HttpStatus.CONFLICT,"course with id "+courseId+" is archived");
        User user = userService.getUserFromAuthentication();
        if(user.getRole() == UserRole.INSTRUCTOR && !user.getId().equals(course.getInstructor().getId()))
                throw new CourseException(HttpStatus.FORBIDDEN,"Instructor can access only it's own courses");

        course.setTitle(courseRequest.getTitle());
        course.setDescription(courseRequest.getDescription());
        course.setCourseLevel(courseRequest.getCourseLevel());
        course.setTags(setTags(courseRequest.getTagNames()));
        course.setUpdatedAt(LocalDateTime.now());
        return courseMapper.toCourseResponse(courseRepo.save(course));
    }

    @Override
    public Course getCourseById(Long courseId) {
        return courseRepo.findById(courseId)
                .orElseThrow(()->new CourseException(HttpStatus.NOT_FOUND,"course with id "+courseId+" not found"));
    }

    @Override
    @CacheEvict(cacheNames = "courses", key="#courseId")
    public void publishCourse(Long courseId) {
        Course course = getCourseById(courseId);
        User user = userService.getUserFromAuthentication();
        if(user.getRole() == UserRole.INSTRUCTOR && !user.getId().equals(course.getInstructor().getId()))
            throw new CourseException(HttpStatus.FORBIDDEN,"Instructor can access only it's own courses");
        if(course.getStatus()!= CourseStatus.DRAFT)
            throw new CourseException(HttpStatus.CONFLICT,"only a DRAFT course  can be published");
        if(course.getLessons().isEmpty())
            throw new CourseException(HttpStatus.CONFLICT,"course with no lessons cannot be published");
        course.setStatus(CourseStatus.PUBLISHED);
        courseRepo.save(course);
    }

    @Override
    @CacheEvict(cacheNames = "courses", key="#courseId")
    public void archiveCourse(Long courseId) {
        Course course = getCourseById(courseId);
        User user = userService.getUserFromAuthentication();
        if(user.getRole() == UserRole.INSTRUCTOR && !user.getId().equals(course.getInstructor().getId()))
            throw new CourseException(HttpStatus.FORBIDDEN,"Instructor can access only it's own courses");
        if(course.getStatus()!= CourseStatus.PUBLISHED)
            throw new CourseException(HttpStatus.CONFLICT,"only a Published course  can be archived");
        course.setStatus(CourseStatus.ARCHIVED);
        courseRepo.save(course);
    }

    @Override
    public Page<CourseResponse> getCourses(String title, String level, String tag, int page, int size, String sort) {
        Pageable pageable ;
        if(sort!=null&&sort.equalsIgnoreCase("newest"))
             pageable=PageRequest.of(page, size, Sort.by(Sort.Direction.DESC,"createdAt"));
        else if(sort!=null&&sort.equalsIgnoreCase("title"))
            pageable=PageRequest.of(page, size, Sort.by( "title"));
        else
            pageable = PageRequest.of(page, size);
        CourseLevel courseLevel;
        try{
            courseLevel =CourseLevel.valueOf(level.toUpperCase());
        }catch(RuntimeException e){
            courseLevel =null;
        }
        Page<Course> courses =courseRepo.findCourses(CourseStatus.PUBLISHED,courseLevel,tag,title,pageable);
        return courses.map(courseMapper::toCourseResponse);
    }

    @Override
    @Cacheable(cacheNames = "courses",key="#courseId")
    public CourseDetailsResponse getCourseDetails(Long courseId) {
        Course course =courseRepo.findCourseDetailsById(courseId).orElseThrow(()->new CourseException(HttpStatus.NOT_FOUND,"course with id "+courseId+" not found"));
        CourseDetailsResponse courseDetailsResponse = courseMapper.toCourseDetailsResponse(course);
        courseDetailsResponse.setInstructorName(course.getInstructor().getFullName());
        return courseDetailsResponse;
    }


}
