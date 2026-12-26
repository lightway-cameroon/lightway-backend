package cm.lightway.navigation_service.roadnetwork.infrastructure.services;

import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.lookupspeedlimits.LookupSpeedLimits;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.lookupspeedlimits.LookupSpeedLimitsInput;
import cm.lightway.navigation_service.shared.application.SpeedLimitLookup;
import cm.lightway.navigation_service.shared.domain.GeoPoint;
import cm.lightway.navigation_service.roadnetwork.domain.entities.SpeedLimitBatch;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SpeedLimitLookupImpl implements SpeedLimitLookup {

    private final LookupSpeedLimits lookupSpeedLimits;

    public SpeedLimitLookupImpl(LookupSpeedLimits lookupSpeedLimits) {
        this.lookupSpeedLimits = lookupSpeedLimits;
    }

    @Override
    public SpeedLimitBatch lookup(List<GeoPoint> points) {
        return lookupSpeedLimits.execute(new LookupSpeedLimitsInput(points)).batch();
    }
}
