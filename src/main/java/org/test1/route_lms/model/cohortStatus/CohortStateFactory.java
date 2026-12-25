package org.test1.route_lms.model.cohortStatus;

import org.springframework.http.HttpStatus;
import org.test1.route_lms.Exception.CohortException;
import org.test1.route_lms.enums.CohortStatus;
import org.test1.route_lms.model.Cohort;

public class CohortStateFactory {
    public static CohortState getStatus(CohortStatus status) {
        return switch (status) {
            case OPEN -> new OpenState();
            case IN_PROGRESS -> new InProgressState();
            case COMPLETED -> new CompleteState();
            case CANCELLED -> new CancelState();
        };
    }

    public static void setState(Cohort cohort, CohortStatus status) {
        if(status == CohortStatus.IN_PROGRESS)
            cohort.getCohortState().inProgress(cohort);
        else if (status == CohortStatus.COMPLETED)
            cohort.getCohortState().complete(cohort);
        else if (status == CohortStatus.CANCELLED)
            cohort.getCohortState().cancel(cohort);
        else
            throw new CohortException(HttpStatus.CONFLICT,"invalid status");

    }
}
