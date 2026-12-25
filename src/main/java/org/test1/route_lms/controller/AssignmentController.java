package org.test1.route_lms.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.test1.route_lms.dto.submission.SubmissionResponse;
import org.test1.route_lms.service.SubmissionService;

@RestController
@RequestMapping("/api/v1/assignments")
@RequiredArgsConstructor
public class AssignmentController {
    public final SubmissionService submissionService;

    @PostMapping("/{id}/submissions")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<SubmissionResponse> submit(@PathVariable Long id, @RequestParam String submissionContent) {
        return ResponseEntity.status(HttpStatus.CREATED).
                body(submissionService.submitAssignment(submissionContent,id));
    }

}
