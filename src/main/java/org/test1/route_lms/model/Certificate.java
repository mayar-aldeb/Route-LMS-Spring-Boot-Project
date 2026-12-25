package org.test1.route_lms.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Certificate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne
    @JoinColumn(nullable = false)
    private Enrollment enrollment;
    @Column(nullable = false,unique = true)
    private String verificationCode;
    @JdbcTypeCode(SqlTypes.NUMERIC)
    @Column(nullable = false,precision = 5, scale = 2)
    private Double finalGrade;
    @Builder.Default
    private LocalDateTime issuedAt=LocalDateTime.now();

}
