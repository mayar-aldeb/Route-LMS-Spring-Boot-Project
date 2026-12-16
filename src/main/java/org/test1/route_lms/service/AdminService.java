package org.test1.route_lms.service;

import org.springframework.stereotype.Service;
import org.test1.route_lms.dto.user.UserRequest;
import org.test1.route_lms.dto.user.UserResponse;
@Service
public interface AdminService {
    UserResponse createInstructor(UserRequest userRequest);
}
