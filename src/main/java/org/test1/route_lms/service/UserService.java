package org.test1.route_lms.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import org.test1.route_lms.dto.user.UserRequest;
import org.test1.route_lms.dto.user.UserResponse;
@Service
public interface UserService extends UserDetailsService {
    UserResponse registerStudent(UserRequest userRequest);
    UserResponse getCurrentUser();


}
