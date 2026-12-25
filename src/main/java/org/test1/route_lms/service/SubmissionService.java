package org.test1.route_lms.service;

import org.springframework.stereotype.Service;
import org.test1.route_lms.dto.submission.GradeSubmissionRequest;
import org.test1.route_lms.dto.submission.SubmissionResponse;

@Service
public interface SubmissionService {
    SubmissionResponse submitAssignment(String submissionContent, Long assignmentId);
    SubmissionResponse gradeSubmission(GradeSubmissionRequest gradeSubmissionRequest, Long submissionId );
    SubmissionResponse getSubmissionById(Long submissionId);

}
