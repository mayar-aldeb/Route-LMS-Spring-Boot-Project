package org.test1.route_lms.mapper;

import org.mapstruct.Mapper;
import org.test1.route_lms.dto.submission.SubmissionResponse;
import org.test1.route_lms.model.Submission;

@Mapper(componentModel = "spring")
public interface SubmissionMapper {
    SubmissionResponse toSubmissionResponse(Submission submission);
}
