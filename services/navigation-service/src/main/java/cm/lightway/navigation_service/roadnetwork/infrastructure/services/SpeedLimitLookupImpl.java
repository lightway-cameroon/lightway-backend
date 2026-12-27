package cm.lightway.navigation_service.roadnetwork.infrastructure.services;

import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.lookupspeedlimits.LookupSpeedLimits;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.lookupspeedlimits.LookupSpeedLimitsInput;
import cm.lightway.navigation_service.roadnetwork.domain.entities.SpeedLimit;
import cm.lightway.navigation_service.roadnetwork.domain.entities.SpeedLimitBatch;
import cm.lightway.navigation_service.shared.application.SpeedLimitLookup;
import cm.lightway.navigation_service.shared.domain.GeoPoint;
import cm.lightway.navigation_service.shared.domain.enums.Coverage;
import cm.lightway.navigation_service.shared.domain.enums.Reliability;
import org.springframework.beans.factory.aot.AotServices;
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
        return new Result(
                batch.limits().stream().map(SpeedLimitLookupImpl::toContract).toList(),
                Coverage.valueOf(batch.coverage().name())
        );
    }

    private static Limit toContract(SpeedLimit limit) {
        return new Limit(
                limit.limitKmh(),
                AotServices.Source.valueOf(limit.source().name()),
                Reliability.valueOf(limit.reliability().name()),
                limit.segmentId(),
                limit.roadType()
        );
    }
}
