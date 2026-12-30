package cm.lightway.navigation_service.roadnetwork.application.usecases.queries.listspeedlimitoverrides;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSpeedOverride;

import java.util.List;

public record ListSpeedLimitOverridesOutput(
        List<RoadSpeedOverride> overrides,
        long totalElements,
        int page,
        int size) {

    public ListSpeedLimitOverridesOutput {
        overrides = List.copyOf(overrides);
    }
}