package org.test1.route_lms.secuirty.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import org.test1.route_lms.Exception.UserException;
import org.test1.route_lms.dto.user.UserRequest;
import org.test1.route_lms.dto.user.UserResponse;
import org.test1.route_lms.enums.UserRole;
import org.test1.route_lms.model.User;
import org.test1.route_lms.secuirty.dto.AuthResponse;
import org.test1.route_lms.secuirty.dto.LoginRequest;
import org.test1.route_lms.service.UserService;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserService userService;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public UserResponse register(UserRequest userRequest){
        UserResponse userResponse=userService.registerStudent(userRequest);
        userResponse.setAuthResponse(CreateAuthToken(userRequest.getEmail()));
        return userResponse;
    }

    public AuthResponse CreateAuthToken(String email){
        UserDetails userDetails =userService.loadUserByUsername(email);
        String token = jwtService.generateToken(userDetails);
        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(jwtService.getExpirationMs())
                .build();
    }

    public AuthResponse login(LoginRequest loginRequest){
        jwtService.loginFailure(loginRequest);
        Authentication authentication;
        String token;
        try{
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            assert userDetails != null;
             token = jwtService.generateToken(userDetails);
        }catch (AuthenticationException ex){
            jwtService.incrementFailedAttempts(loginRequest.getEmail());
            throw ex;
        }
        jwtService.resetFailedAttempts(loginRequest.getEmail());
        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(jwtService.getExpirationMs())
                .build();
    }



}
