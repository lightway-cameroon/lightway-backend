package cm.lightway.navigation_service.roadnetwork.infrastructure.services.speedlimit;

import cm.lightway.navigation_service.roadnetwork.domain.repositories.SpeedLimitResolver;
import cm.lightway.navigation_service.shared.domain.enums.Coverage;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;
import cm.lightway.navigation_service.shared.domain.enums.LimitSource;
import cm.lightway.navigation_service.shared.domain.enums.Reliability;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;
import cm.lightway.navigation_service.roadnetwork.domain.entities.SpeedLimit;
import cm.lightway.navigation_service.roadnetwork.domain.entities.SpeedLimitBatch;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@ConditionalOnProperty(name = "navigation.speed-limit.stub", havingValue = "true", matchIfMissing = true)
public class StubSpeedLimitResolver implements SpeedLimitResolver {

    private final int limitKmh;

    public StubSpeedLimitResolver(@Value("${navigation.speed-limit.stub-kmh:50}") int limitKmh) {
        this.limitKmh = limitKmh;
    }

    @Override
    public SpeedLimitBatch resolve(List<GeoPoint> points) {
        SpeedLimit limit = new SpeedLimit(limitKmh, LimitSource.OSM, Reliability.MOYENNE, "stub-segment", RoadType.NON_CLASSEE.name());
        return new SpeedLimitBatch(points.stream().map(point -> limit).toList(), Coverage.COMPLETE);
    }
}
