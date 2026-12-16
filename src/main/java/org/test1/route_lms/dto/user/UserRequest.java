package org.test1.route_lms.dto.user;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UserRequest {
    @NotBlank
    @NotNull
    @Size(min = 3, max = 100)
    private String fullName;
    @Email
    @NotNull
    @NotBlank
    private String email;
    @NotNull
    @NotBlank
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,}$")
    private String password;
    @Pattern(regexp = "01[0125]\\d{8}",message = "invalid phone number.")
    private String phone;

}
