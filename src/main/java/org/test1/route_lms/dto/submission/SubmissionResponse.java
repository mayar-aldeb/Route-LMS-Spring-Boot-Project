package org.test1.route_lms.dto.submission;

import lombok.Getter;
import lombok.Setter;
import org.test1.route_lms.enums.SubmissionStatus;


import java.time.LocalDateTime;
@Getter
@Setter
public class SubmissionResponse {
    private Long id;
    private String content;
    private LocalDateTime submittedAt;
    private Boolean late;
    private Double score;
    private Double finalScore;
    private String feedback;
    private SubmissionStatus status;
}
