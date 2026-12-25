package org.test1.route_lms.dto.certificate;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
@Getter
@Setter
public class CertificateResponse {
    private String studentName;
    private String courseTitle;
    private Double finalGrade;
    private LocalDateTime issueDate;
}
