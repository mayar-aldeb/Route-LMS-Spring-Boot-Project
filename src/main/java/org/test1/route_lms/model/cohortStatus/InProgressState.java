package org.test1.route_lms.model.cohortStatus;

import org.test1.route_lms.enums.CohortStatus;
import org.test1.route_lms.model.Cohort;

public class InProgressState extends CohortState {
    @Override
    public void cancel(Cohort cohort){
        cohort.setCohortState(new CancelState());
        cohort.setStatus(CohortStatus.CANCELLED);
    }
    @Override
    public void complete(Cohort cohort){
        cohort.setCohortState(new CompleteState());
        cohort.setStatus(CohortStatus.COMPLETED);
    }
}
