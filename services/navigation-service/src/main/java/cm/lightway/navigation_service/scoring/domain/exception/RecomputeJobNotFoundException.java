package cm.lightway.navigation_service.scoring.domain.exception;

import cm.lightway.navigation_service.shared.domain.exception.DomainException;

public class RecomputeJobNotFoundException extends DomainException {

    public RecomputeJobNotFoundException() {
        super("RECOMPUTE_JOB_NOT_FOUND", "Lot de recalcul introuvable");
    }
}
