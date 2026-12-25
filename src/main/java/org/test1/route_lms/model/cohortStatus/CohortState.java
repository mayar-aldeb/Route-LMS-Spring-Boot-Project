package org.test1.route_lms.model.cohortStatus;

import org.springframework.http.HttpStatus;
import org.test1.route_lms.Exception.CohortException;
import org.test1.route_lms.model.Cohort;

public abstract class CohortState {
    public void inProgress(Cohort cohort) {
        throw new CohortException(HttpStatus.CONFLICT,"invalid status");
    }
    public void complete(Cohort cohort) {
        throw new CohortException(HttpStatus.CONFLICT,"invalid status");
    }
    public void cancel(Cohort cohort) {
        throw new CohortException(HttpStatus.CONFLICT,"invalid status");
    }

}
