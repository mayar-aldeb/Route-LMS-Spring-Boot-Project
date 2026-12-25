package org.test1.route_lms.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.test1.route_lms.dto.Cohort.StudentResponse;
import org.test1.route_lms.dto.assignment.AssignmentRequest;
import org.test1.route_lms.dto.assignment.AssignmentResponse;
import org.test1.route_lms.service.AssignmentService;
import org.test1.route_lms.service.CohortService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/cohorts")
@RequiredArgsConstructor
public class CohortController {
    private final CohortService cohortService;
    private final AssignmentService assignmentService;


    @PostMapping("/{id}/enrollments")
    @PreAuthorize("hasRole('STUDENT')")
    public void enroll(@PathVariable Long id){
        cohortService.enroll(id);
    }

    @PostMapping("/{id}/assignments")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<AssignmentResponse> createAssignment(@PathVariable Long id, @RequestBody @Valid AssignmentRequest assignmentRequest){
        return ResponseEntity.status(HttpStatus.CREATED).body(assignmentService.createAssignment(id,assignmentRequest));
    }

    @GetMapping("/{id}/leaderboard")
    @PreAuthorize("hasAnyRole('STUDENT','INSTRUCTOR')")
    public ResponseEntity<List<StudentResponse>> Leaderboard(@PathVariable Long id){
        return ResponseEntity.ok(cohortService.getLeaderboard(id));
    }



}
