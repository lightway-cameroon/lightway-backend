package cm.lightway.navigation_service.roadnetwork.domain.entities;

import cm.lightway.navigation_service.roadnetwork.domain.enums.Coverage;import java.util.List;

public record SpeedLimitBatch(List<SpeedLimit> limits, Coverage coverage) {

    public SpeedLimitBatch {
        limits = List.copyOf(limits);
    }
}
