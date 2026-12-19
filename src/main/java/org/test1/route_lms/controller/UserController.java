package org.test1.route_lms.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.test1.route_lms.dto.user.UserResponse;
import org.test1.route_lms.service.UserService;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('STUDENT','ADMIN','INSTRUCTOR')")
    public ResponseEntity<UserResponse> getUserDetails(){
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.getUserDetails());
    }
}
