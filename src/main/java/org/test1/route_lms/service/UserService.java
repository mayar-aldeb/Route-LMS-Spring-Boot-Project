package org.test1.route_lms.service;

import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import org.test1.route_lms.dto.user.UserRequest;
import org.test1.route_lms.dto.user.UserResponse;
import org.test1.route_lms.model.User;

@Service
public interface UserService extends UserDetailsService {
    UserResponse registerStudent(UserRequest userRequest);
    UserResponse getUserDetails();
    User getUserFromAuthentication();
    User getUserById(Long userId);



}
