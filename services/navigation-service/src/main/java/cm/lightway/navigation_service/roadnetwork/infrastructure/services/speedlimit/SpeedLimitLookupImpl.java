package cm.lightway.navigation_service.roadnetwork.infrastructure.services.speedlimit;

import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.lookupspeedlimits.LookupSpeedLimits;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.lookupspeedlimits.LookupSpeedLimitsInput;
import cm.lightway.navigation_service.roadnetwork.domain.entities.SpeedLimit;
import cm.lightway.navigation_service.roadnetwork.domain.entities.SpeedLimitBatch;
import cm.lightway.navigation_service.shared.application.SpeedLimitLookup;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SpeedLimitLookupImpl implements SpeedLimitLookup {

    private final LookupSpeedLimits lookupSpeedLimits;

    public SpeedLimitLookupImpl(LookupSpeedLimits lookupSpeedLimits) {
        this.lookupSpeedLimits = lookupSpeedLimits;
    }

    @Override
    public Result lookup(List<GeoPoint> points) {
        SpeedLimitBatch batch = lookupSpeedLimits.execute(new LookupSpeedLimitsInput(points)).batch();
        return new Result(batch.limits().stream().map(SpeedLimitLookupImpl::toContract).toList(), batch.coverage());
    }

    private static Limit toContract(SpeedLimit limit) {
        return new Limit(limit.limitKmh(), limit.source(), limit.reliability(), limit.segmentId(), limit.roadType());
    }
}
