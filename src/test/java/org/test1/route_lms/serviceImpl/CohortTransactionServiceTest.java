package org.test1.route_lms.serviceImpl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import org.test1.route_lms.Exception.CohortException;
import org.test1.route_lms.enums.CohortStatus;
import org.test1.route_lms.enums.EnrollmentStatus;
import org.test1.route_lms.model.Cohort;
import org.test1.route_lms.model.Course;
import org.test1.route_lms.model.Enrollment;
import org.test1.route_lms.model.User;
import org.test1.route_lms.repository.CohortRepo;

import org.test1.route_lms.service.EnrollmentService;
import org.test1.route_lms.service.UserService;

import java.util.Collections;
import java.util.List;
import java.util.Optional;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class CohortTransactionServiceTest {
    @Mock
    private CohortRepo cohortRepo;
    @Mock
    private UserService userService;
    @Mock
    private EnrollmentService enrollmentService;

    @InjectMocks
    private CohortTransactionService cohortTransactionService;


    @Test
    void enroll_shouldThrowException_whenCohortIsNotOpen() {
        Cohort cohort=Cohort.builder()
                .status(CohortStatus.IN_PROGRESS)
                .build();
        when(cohortRepo.findById(anyLong())).thenReturn(Optional.of(cohort));
        CohortException exception = assertThrows(
                CohortException.class,
                () -> cohortTransactionService.enrollAttempt(1L)
        );
        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertEquals("409 COHORT_NOT_OPEN", exception.getMessage());

    }

    @Test
    void enroll_shouldThrowException_whenStudentAlreadyEnrolled() {
        User student=mock(User.class);
        Cohort cohort=mock(Cohort.class);
        User existingStudent = mock(User.class);
        Enrollment existingEnrollment = mock(Enrollment.class);


        when(userService.getUserFromAuthentication()).thenReturn(student);
        when(student.getId()).thenReturn(1L);

        when(cohort.getStatus()).thenReturn(CohortStatus.OPEN);
        when(cohortRepo.findById(anyLong())).thenReturn(Optional.of(cohort));

        existingEnrollment.setStudent(existingStudent);
        when(cohort.getEnrollments()).thenReturn(List.of(existingEnrollment));

        when(existingEnrollment.getStudent()).thenReturn(existingStudent);
        when(existingStudent.getId()).thenReturn(1L);
        when(cohort.getEnrollments()).thenReturn(List.of(existingEnrollment));
        CohortException exception = assertThrows(
                CohortException.class,
                () -> cohortTransactionService.enrollAttempt(1L)
        );
        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertEquals("409 ALREADY_ENROLLED", exception.getMessage());

    }

    @Test
    void enroll_shouldThrowException_whenPrerequisiteNotMet() {
        User student=User.builder()
                .id(1L)
                .enrollments(Collections.emptyList())
                .build();
        Course prerequisite=Course.builder()
                .id(1L)
                .build();
        Course course=Course.builder()
                .id(2L)
                .prerequisite(prerequisite)
                .build();
        Cohort cohort =Cohort
                .builder()
                .status(CohortStatus.OPEN)
                .enrollments(Collections.emptyList())
                .course(course)
                .build();
        when(cohortRepo.findById(anyLong())).thenReturn(Optional.of(cohort));
        when(userService.getUserFromAuthentication()).thenReturn(student);
        CohortException exception = assertThrows(
                CohortException.class,
                () -> cohortTransactionService.enrollAttempt(1L)
        );
        assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, exception.getStatusCode());
        assertEquals("422 PREREQUISITE_NOT_MET", exception.getMessage());

    }

    @Test
    void enroll_shouldThrowException_whenPrerequisiteNotMet_notPassedEnrollment() {
        Course prerequisite=Course.builder()
                .id(1L)
                .build();
        Course course=Course.builder()
                .id(2L)
                .prerequisite(prerequisite)
                .build();
        Cohort cohort =Cohort
                .builder()
                .status(CohortStatus.OPEN)
                .enrollments(Collections.emptyList())
                .course(course)
                .build();

        Enrollment enrollment =Enrollment.builder()
                .cohort(Cohort
                        .builder()
                        .status(CohortStatus.OPEN)
                        .course(prerequisite)
                        .build())
                .status(EnrollmentStatus.ACTIVE)
                .build();

        User student=User.builder()
                .id(1L)
                .enrollments(List.of(enrollment))
                .build();
        when(cohortRepo.findById(anyLong())).thenReturn(Optional.of(cohort));
        when(userService.getUserFromAuthentication()).thenReturn(student);
        CohortException exception = assertThrows(
                CohortException.class,
                () -> cohortTransactionService.enrollAttempt(1L)
        );
        assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, exception.getStatusCode());
        assertEquals("422 PREREQUISITE_NOT_MET", exception.getMessage());

    }

    @Test
    void enroll_shouldThrowException_whenCohortIsFull() {
        Course prerequisite=Course.builder()
                .id(1L)
                .build();
        Course course=Course.builder()
                .id(2L)
                .prerequisite(prerequisite)
                .build();
        Cohort cohort =Cohort
                .builder()
                .status(CohortStatus.OPEN)
                .enrollments(Collections.emptyList())
                .course(course)
                .enrollmentCount(10)
                .capacity(10)
                .build();
        Enrollment enrollment =Enrollment.builder()
                .cohort(Cohort
                        .builder()
                        .status(CohortStatus.OPEN)
                        .course(prerequisite)
                        .build())
                .status(EnrollmentStatus.PASSED)
                .build();

        User student=User.builder()
                .id(1L)
                .enrollments(List.of(enrollment))
                .build();
        when(cohortRepo.findById(anyLong())).thenReturn(Optional.of(cohort));
        when(userService.getUserFromAuthentication()).thenReturn(student);

        CohortException exception = assertThrows(
                CohortException.class,
                () -> cohortTransactionService.enrollAttempt(1L)
        );
        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertEquals("409 COHORT_FULL", exception.getMessage());
        verifyNoInteractions(enrollmentService);
    }

    @Test
    void enroll_shouldSaveEnrollment_whenAllConditionsAreMet() {
        Course prerequisite=Course.builder()
                .id(1L)
                .build();
        Course course=Course.builder()
                .id(2L)
                .prerequisite(prerequisite)
                .build();
        Cohort cohort =Cohort
                .builder()
                .status(CohortStatus.OPEN)
                .enrollments(Collections.emptyList())
                .course(course)
                .enrollmentCount(0)
                .capacity(10)
                .build();
        Enrollment enrollment =Enrollment.builder()
                .cohort(Cohort
                        .builder()
                        .status(CohortStatus.OPEN)
                        .course(prerequisite)
                        .build())
                .status(EnrollmentStatus.PASSED)
                .build();
        User student=User.builder()
                .id(1L)
                .enrollments(List.of(enrollment))
                .build();
        when(cohortRepo.findById(anyLong())).thenReturn(Optional.of(cohort));
        when(userService.getUserFromAuthentication()).thenReturn(student);
        when(enrollmentService.saveEnrollment(any(Enrollment.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Enrollment result = cohortTransactionService.enrollAttempt(1L);
        assertNotNull(result);
        assertSame(student, result.getStudent());
        assertSame(cohort, result.getCohort());
        verify(enrollmentService).saveEnrollment(any(Enrollment.class));
    }


//    @Test
//    void enroll_LastSeatProtection() throws Exception {
//        ExecutorService executor = Executors.newFixedThreadPool(10);
//
//        CountDownLatch ready = new CountDownLatch(10);
//        CountDownLatch start = new CountDownLatch(1);
//
//        List<Future<Boolean>> results = new ArrayList<>();
//        List<User> students = new ArrayList<>();
//        for (long i = 1; i < 10; i++) {
//            students.add(userRepo.save(
//                    User.builder()
//                            .email("student" + i + "@test.com")
//                            .password("encodedPassword")
//                            .role(UserRole.STUDENT)
//                            .build()
//            ));
//        }
//
//        try {
//            for (int i = 0; i < 10; i++) {
//                User student = students.get(i); // 10 persisted students
//
//                results.add(executor.submit(() -> {
//                    Authentication authentication =
//                            new UsernamePasswordAuthenticationToken(
//                                    student.getEmail(),
//                                    null,
//                                    List.of()
//                            );
//
//                    SecurityContext context = SecurityContextHolder.createEmptyContext();
//                    context.setAuthentication(authentication);
//                    SecurityContextHolder.setContext(context);
//                    ready.countDown();
//                    start.await();
//
//                    try {
//                        cohortServiceImpl.enroll(1L);
//                        return true;
//                    } catch (CohortException |
//                             ObjectOptimisticLockingFailureException e) {
//                        return false;
//                    } finally {
//                        SecurityContextHolder.clearContext();
//                    }
//                }));
//            }
//
//            ready.await();
//            start.countDown();
//
//            long successes = 0;
//
//            for (Future<Boolean> result : results) {
//                if (result.get()) {
//                    successes++;
//                }
//            }
//
//            assertEquals(1, successes);
//
//        } finally {
//            executor.shutdownNow();
//        }
//    }


}
