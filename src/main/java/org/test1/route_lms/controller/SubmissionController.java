package org.test1.route_lms.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.test1.route_lms.dto.submission.GradeSubmissionRequest;
import org.test1.route_lms.dto.submission.SubmissionResponse;
import org.test1.route_lms.service.SubmissionService;

@RestController
@RequestMapping("/api/v1/submissions")
@RequiredArgsConstructor
public class SubmissionController {
    private final SubmissionService submissionService;

    @PutMapping("/{id}/grade")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<SubmissionResponse> gradeSubmission(@PathVariable Long id,@RequestBody @Valid GradeSubmissionRequest gradeSubmissionRequest){
        return ResponseEntity.ok(submissionService.gradeSubmission(gradeSubmissionRequest, id));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR','STUDENT')")
    public ResponseEntity<SubmissionResponse> submission(@PathVariable Long id){
        return ResponseEntity.ok(submissionService.getSubmissionById(id));
    }

}
