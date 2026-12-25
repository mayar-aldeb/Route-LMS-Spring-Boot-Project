package org.test1.route_lms.serviceImpl;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.test1.route_lms.model.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
@ExtendWith(MockitoExtension.class)
public class CohortServiceImplTest {

    @InjectMocks
    CohortServiceImpl cohortServiceImpl;

    @ParameterizedTest
    @MethodSource("finalGradeTestCases")
    void shouldCalculateFinalGrade(Enrollment enrollment, BigDecimal expected){
        BigDecimal actual = cohortServiceImpl.calculateGrade(enrollment);
        assertEquals(2,actual.scale());
        assertEquals(0, expected.compareTo(actual));
    }

    private static Submission createSubmission(Double score){
        User student1 = new User();
        student1.setId(1L);
        Submission submission = new Submission();
        submission.setFinalScore(score);
        submission.setStudent(student1);
        return submission;
    }


    private static Assignment createAssignment(int maxScore,List<Submission> submissions){
        Assignment assignment = new Assignment();
        assignment.setMaxScore(maxScore);
        assignment.setSubmissions(submissions);
        return assignment;
    }

    private static Enrollment createEnrollment(List<Assignment> assignments) {
        Cohort cohort = Cohort.builder()
                .assignments(assignments)
                .build();
        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(User.builder().id(1L).build());
        enrollment.setCohort(cohort);

        return enrollment;
    }

    static Stream<Arguments> finalGradeTestCases() {
        List<Assignment> assignments = new ArrayList<>();
        assignments.add(createAssignment(20,List.of(createSubmission(20.0))));
        assignments.add(createAssignment(30,List.of(createSubmission(30.0))));
        assignments.add(createAssignment(50,List.of(createSubmission(50.0))));
        Enrollment enrollment1 = createEnrollment(assignments);

        List<Assignment> assignments1 = new ArrayList<>();
        assignments1.add(createAssignment(20,List.of(createSubmission(15.0))));
        assignments1.add(createAssignment(30,List.of(createSubmission(25.0))));
        assignments1.add(createAssignment(30,List.of(createSubmission(29.0))));
        assignments1.add(createAssignment(50,List.of(createSubmission(50.0))));
        Enrollment enrollment2 = createEnrollment(assignments1);

        List<Assignment> assignments2 = new ArrayList<>();
        assignments2.add(createAssignment(20,List.of(createSubmission(0.0))));
        assignments2.add(createAssignment(30,List.of(createSubmission(0.0))));
        assignments2.add(createAssignment(100,List.of(createSubmission(0.0))));
        Enrollment enrollment3 = createEnrollment(assignments2);

        List<Assignment> assignments3 = new ArrayList<>();
        assignments3.add(createAssignment(20,List.of(createSubmission(15.0))));
        assignments3.add(createAssignment(30,List.of()));
        Enrollment enrollment4 = createEnrollment(assignments3);

        List<Assignment> assignments4 = new ArrayList<>();
        assignments4.add(createAssignment(20,List.of()));
        assignments4.add(createAssignment(30,List.of()));
        Enrollment enrollment5 = createEnrollment(assignments4);

        Enrollment enrollment6 = createEnrollment(List.of());

        List<Assignment> assignments5 = new ArrayList<>();
        assignments5.add(createAssignment(50,List.of(createSubmission(40.0))));
        assignments5.add(createAssignment(50,List.of(createSubmission(43.33))));
        assignments5.add(createAssignment(100,List.of(createSubmission(null))));
        Enrollment enrollment7 = createEnrollment(assignments5);


        return Stream.of(
                Arguments.of(enrollment1, new BigDecimal("100.00")),
                Arguments.of(enrollment2, new BigDecimal("91.54")),
                Arguments.of(enrollment3, new BigDecimal("0.00")),
                Arguments.of(enrollment4,new BigDecimal("30.00")),
                Arguments.of(enrollment5,new BigDecimal("0.00")),
                Arguments.of(enrollment6,new BigDecimal("0.00")),
                Arguments.of(enrollment7,new BigDecimal("41.67"))


        );
    }
}
