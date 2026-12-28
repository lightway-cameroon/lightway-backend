package cm.lightway.navigation_service.roadnetwork.infrastructure.api.responses;

import cm.lightway.navigation_service.shared.domain.enums.Coverage;
import cm.lightway.navigation_service.shared.domain.enums.LimitSource;
import cm.lightway.navigation_service.shared.domain.enums.Reliability;

import java.util.List;

public record SpeedLimitResponse(List<Limit> limits, Coverage coverage) {

    public SpeedLimitResponse {
        limits = List.copyOf(limits);
    }

    public record Limit(Integer limitKmh, LimitSource source, Reliability reliability, String segmentId, String roadType) {
    }
}
