package cm.lightway.navigation_service.roadnetwork.application.usecases.queries.lookupspeedlimits;

import cm.lightway.navigation_service.roadnetwork.domain.exceptions.BatchTooLargeException;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.SpeedLimitResolver;
import cm.lightway.navigation_service.shared.application.SpeedLimitLookup;

public final class LookupSpeedLimits {

    private final SpeedLimitResolver resolver;

    public LookupSpeedLimits(SpeedLimitResolver resolver) {
        this.resolver = resolver;
    }

    public LookupSpeedLimitsOutput execute(LookupSpeedLimitsInput input) {
        if (input.points().size() > SpeedLimitLookup.MAX_BATCH) {
            throw new BatchTooLargeException(input.points().size(), SpeedLimitLookup.MAX_BATCH);
        }
        return new LookupSpeedLimitsOutput(resolver.resolve(input.points()));
    }
}
