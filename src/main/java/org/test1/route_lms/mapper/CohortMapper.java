package org.test1.route_lms.mapper;

import org.mapstruct.Mapper;
import org.test1.route_lms.dto.Cohort.CohortReportResponse;
import org.test1.route_lms.dto.Cohort.CohortRequest;
import org.test1.route_lms.dto.Cohort.CohortResponse;
import org.test1.route_lms.model.Cohort;
import org.test1.route_lms.model.CohortReport;

@Mapper(componentModel = "spring")
public interface CohortMapper {
    Cohort mapToCohort(CohortRequest cohortRequest);
    CohortResponse mapToCohortResponse(Cohort cohort);
    CohortReportResponse toCohortReportResponse(CohortReport cohortReport);
}
