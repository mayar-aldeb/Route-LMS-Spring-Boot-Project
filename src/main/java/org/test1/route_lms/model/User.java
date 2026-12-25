package org.test1.route_lms.model;

import jakarta.persistence.*;
import lombok.*;
import org.test1.route_lms.enums.UserRole;

import java.time.LocalDateTime;
import java.util.List;
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false , length = 100)
    private String fullName;
    @Column(nullable = false,unique = true)
    private String email;
    @Column(nullable = false)
    private String password;
    private String phone;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;
    @Builder.Default
    private LocalDateTime createdAt= LocalDateTime.now();
    @OneToMany(mappedBy = "student")
    private List<Enrollment> enrollments;



}
