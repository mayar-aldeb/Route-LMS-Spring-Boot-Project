package org.test1.route_lms.ServiceImpl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.test1.route_lms.Exception.UserException;
import org.test1.route_lms.dto.user.UserRequest;
import org.test1.route_lms.dto.user.UserResponse;
import org.test1.route_lms.enums.UserRole;
import org.test1.route_lms.mapper.UserMapper;
import org.test1.route_lms.model.User;
import org.test1.route_lms.repository.UserRepo;
import org.test1.route_lms.secuirty.service.AuthService;
import org.test1.route_lms.service.AdminService;
@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {
    private final UserRepo userRepo;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthService authService;

    @Override
    public UserResponse createInstructor(UserRequest userRequest) {
        if (userRepo.existsByEmailIgnoreCase(userRequest.getEmail()))
            throw new UserException(HttpStatus.CONFLICT,"Email already in use");
        User user = userMapper.mapToUser(userRequest);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(UserRole.INSTRUCTOR);
        userRepo.save(user);
        UserResponse  userResponse = userMapper.mapToUserResponse(user);
        userResponse.setAuthResponse(authService.CreateAuthToken(user.getEmail()));
        return userResponse;
    }
}
