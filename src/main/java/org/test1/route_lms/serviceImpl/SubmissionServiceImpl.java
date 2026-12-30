package org.test1.route_lms.serviceImpl;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test1.route_lms.Exception.AssignmentException;
import org.test1.route_lms.dto.notification.SubmissionGrade;
import org.test1.route_lms.dto.submission.GradeSubmissionRequest;
import org.test1.route_lms.dto.submission.SubmissionResponse;
import org.test1.route_lms.enums.EnrollmentStatus;
import org.test1.route_lms.enums.SubmissionStatus;
import org.test1.route_lms.enums.UserRole;
import org.test1.route_lms.mapper.SubmissionMapper;
import org.test1.route_lms.model.Assignment;
import org.test1.route_lms.model.Submission;
import org.test1.route_lms.model.User;
import org.test1.route_lms.repository.SubmissionRepo;
import org.test1.route_lms.service.AssignmentService;
import org.test1.route_lms.service.SubmissionService;
import org.test1.route_lms.service.UserService;
import org.test1.route_lms.strategy.LatePolicyFactory;
import org.test1.route_lms.strategy.LatePolicyStrategy;

@Service
@RequiredArgsConstructor
public class SubmissionServiceImpl implements SubmissionService {
    private final SubmissionRepo submissionRepo;
    private final UserService userService;
    private final AssignmentService assignmentService;
    private final LatePolicyFactory latePolicyFactory;
    private final SubmissionMapper submissionMapper;
    private final ApplicationEventPublisher publisher;

    @Override
    public SubmissionResponse submitAssignment(String submissionContent, Long AssignmentId) {
        User student=userService.getUserFromAuthentication();
        Assignment assignment=assignmentService.getAssignmentById(AssignmentId);
        if(student.getEnrollments().stream()
                .noneMatch(enrollment ->
                enrollment.getCohort().getId()
                        .equals(assignment.getCohort().getId())
                        && enrollment.getStatus()== EnrollmentStatus.ACTIVE)){
            throw new AssignmentException(HttpStatus.CONFLICT,"no enrollment found");
        }
        if(submissionRepo.existsByAssignmentIdAndStudentId(AssignmentId,student.getId()))
            throw new AssignmentException(HttpStatus.CONFLICT,"student already submitted");
        Submission submission=new Submission();
        submission.setStudent(student);
        submission.setAssignment(assignment);
        submission.setContent(submissionContent);
        if(submission.getSubmittedAt().isAfter(submission.getAssignment().getDueAt())) {
            LatePolicyStrategy latePolicyStrategy=latePolicyFactory.getStrategy(submission.getAssignment().getLatePolicy());
            submission = latePolicyStrategy.applyLatePolicy(submission);
        }
        return submissionMapper.toSubmissionResponse(submissionRepo.save(submission));
    }

    @Override
    @Transactional
    public SubmissionResponse gradeSubmission(GradeSubmissionRequest gradeSubmissionRequest, Long submissionId) {
        User instructor=userService.getUserFromAuthentication();
        Submission submission=submissionRepo.findById(submissionId).orElseThrow(()->new AssignmentException(HttpStatus.NOT_FOUND,"no submission found"));
        if(!submission.getAssignment().getCohort().getCourse().getInstructor().getId().equals(instructor.getId()))
            throw new AssignmentException(HttpStatus.CONFLICT,"instructor hasn't access");
        if(gradeSubmissionRequest.getScore()>submission.getAssignment().getMaxScore())
            throw new AssignmentException(HttpStatus.CONFLICT,"score is bigger than max score");
        if(submission.getStatus()==SubmissionStatus.GRADED)
            throw new AssignmentException(HttpStatus.CONFLICT,"Already graded");
        submission.setScore(gradeSubmissionRequest.getScore());
        submission.setFeedback(gradeSubmissionRequest.getFeedback());
        submission.setStatus(SubmissionStatus.GRADED);
        Double finalGrade=submission.getScore();
        if(submission.getLate())
            finalGrade= finalGrade-finalGrade*(submission.getAssignment().getPenaltyPercent().doubleValue()/100);
        submission.setFinalScore(finalGrade);
        SubmissionResponse response= submissionMapper.toSubmissionResponse(submissionRepo.save(submission));
        publisher.publishEvent(new SubmissionGrade("SUBMISSION_GRADED",
                submission.getStudent().getEmail(),
                submission.getStudent().getId(),
                submission.getAssignment().getTitle(),
                submission.getFinalScore()));
        return response;
    }

    @Override
    public SubmissionResponse getSubmissionById(Long submissionId) {
        User user=userService.getUserFromAuthentication();
        Submission submission=submissionRepo.findById(submissionId).orElseThrow(()->new AssignmentException(HttpStatus.NOT_FOUND,"no submission found"));
        if(user.getRole()==UserRole.ADMIN ||
          (user.getRole()== UserRole.STUDENT && submission.getStudent().getId().equals(user.getId())) ||
          (user.getRole() == UserRole.INSTRUCTOR && submission.getAssignment().getCohort().getCourse().getInstructor().getId().equals(user.getId()))){
            return submissionMapper.toSubmissionResponse(submission);
        }
        throw new AssignmentException(HttpStatus.NOT_FOUND,"no submission found");
    }
}
