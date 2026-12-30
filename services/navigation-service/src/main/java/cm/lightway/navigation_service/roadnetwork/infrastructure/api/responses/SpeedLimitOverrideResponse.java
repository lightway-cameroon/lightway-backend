package cm.lightway.navigation_service.roadnetwork.infrastructure.api.responses;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSpeedOverride;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record SpeedLimitOverrideResponse(
        UUID id,
        UUID segmentId,
        Integer limitKmh,
        boolean active,
        String reason,
        UUID createdBy,
        Instant createdAt) {

    public static SpeedLimitOverrideResponse from(RoadSpeedOverride override) {
        return new SpeedLimitOverrideResponse(
                override.id(), override.segmentId(), override.limitKmh(), override.active(), override.reason(),
                override.createdBy(), override.createdAt());
    }

    public record Page(List<SpeedLimitOverrideResponse> overrides, long totalElements, int page, int size) {
        public Page {
            overrides = List.copyOf(overrides);
        }
    }
}