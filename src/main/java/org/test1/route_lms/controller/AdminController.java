package org.test1.route_lms.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.test1.route_lms.dto.Cohort.CohortReportResponse;
import org.test1.route_lms.dto.Cohort.CohortRequest;
import org.test1.route_lms.dto.Cohort.CohortResponse;
import org.test1.route_lms.dto.enrollment.CohortEnrollmentResponse;
import org.test1.route_lms.dto.user.UserRequest;
import org.test1.route_lms.dto.user.UserResponse;
import org.test1.route_lms.service.AdminService;
import org.test1.route_lms.service.CohortService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {
    private final AdminService adminService;
    private final CohortService cohortService;

    @PostMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> createInstructor(@RequestBody @Valid UserRequest userRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createInstructor(userRequest));
    }

    @PostMapping("/cohorts")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CohortResponse> createCohort(@RequestBody @Valid CohortRequest cohortRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cohortService.createCohort(cohortRequest));
    }

    @PatchMapping("/cohorts/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public void changeStatus(@PathVariable Long id, @RequestParam String status) {
        cohortService.changeCohortStatus(id, status);
    }

    @GetMapping("cohorts/{id}/enrollments")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public Page<CohortEnrollmentResponse> getCohortEnrollments(@PathVariable Long id,
                                                               @RequestParam(defaultValue = "0") int page,
                                                               @RequestParam(defaultValue = "10") int size) {
        return cohortService.getEnrollmentsByCohortId(id, page, size);
    }

    @PostMapping("/cohorts/{id}/close")
    @PreAuthorize("hasRole('ADMIN')")
    public void closeCohort(@PathVariable Long id) {
        cohortService.closeCohort(id);
    }

    @GetMapping("reports/cohorts")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<CohortReportResponse>> reportCohorts(@RequestParam Long minEnrollments) {
        return ResponseEntity.ok(cohortService.getCohortReport(minEnrollments));
    }






}