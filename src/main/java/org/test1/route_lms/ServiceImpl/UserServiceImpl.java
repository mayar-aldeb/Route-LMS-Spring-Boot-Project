package org.test1.route_lms.ServiceImpl;

import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.test1.route_lms.Exception.UserException;
import org.test1.route_lms.dto.user.UserRequest;
import org.test1.route_lms.dto.user.UserResponse;
import org.test1.route_lms.enums.UserRole;
import org.test1.route_lms.mapper.UserMapper;
import org.test1.route_lms.model.User;
import org.test1.route_lms.repository.UserRepo;
import org.test1.route_lms.service.UserService;

import static org.springframework.security.core.userdetails.User.withUsername;
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepo userRepo;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(@NonNull String email){
        User user = userRepo.findUserByEmailIgnoreCase(email)
                .orElseThrow(()->new UserException(HttpStatus.UNAUTHORIZED,"wrong email or password."));
        return withUsername(user.getEmail())
                .password(user.getPassword())
                .authorities(new SimpleGrantedAuthority("ROLE_"+user.getRole().name())).build();
    }

    @Override
    public User getUserFromAuthentication(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null)
            throw new UserException(HttpStatus.CONFLICT,"Invalid username or password");
        String email = authentication.getName();
        return userRepo.findUserByEmailIgnoreCase(email).orElseThrow
                (()->new UserException(HttpStatus.CONFLICT,"Invalid username or password" ));
    }

    @Override
    public User getUserById(Long userId) {
        return userRepo.findById(userId).orElseThrow(()->new UserException(HttpStatus.NOT_FOUND,"user not found"));
    }

    @Override
    public UserResponse getUserDetails() {
        return userMapper.mapToUserResponse(getUserFromAuthentication());
    }

    @Override
    public UserResponse registerStudent(UserRequest userRequest) {
        if (userRepo.existsByEmailIgnoreCase(userRequest.getEmail()))
            throw new UserException(HttpStatus.CONFLICT,"Email already in use");
        User user = userMapper.mapToUser(userRequest);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(UserRole.STUDENT);
        userRepo.save(user);
        return userMapper.mapToUserResponse(user);
    }


}
