package org.test1.route_lms.dto.user;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.test1.route_lms.enums.UserRole;
import org.test1.route_lms.secuirty.dto.AuthResponse;

@Getter
@Setter
@NoArgsConstructor
public class UserResponse {
    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private UserRole role;
    private AuthResponse authResponse;
}
