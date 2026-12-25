package org.test1.route_lms.model.cohortStatus;

import org.test1.route_lms.enums.CohortStatus;
import org.test1.route_lms.model.Cohort;

public class OpenState extends CohortState {

    @Override
    public void inProgress(Cohort cohort){
        cohort.setCohortState(new InProgressState());
        cohort.setStatus(CohortStatus.IN_PROGRESS);
    }
    @Override
    public void cancel(Cohort cohort){
        cohort.setCohortState(new CancelState());
        cohort.setStatus(CohortStatus.CANCELLED);
    }
}
