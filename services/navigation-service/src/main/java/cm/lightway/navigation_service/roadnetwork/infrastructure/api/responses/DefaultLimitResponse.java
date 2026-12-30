package cm.lightway.navigation_service.roadnetwork.infrastructure.api.responses;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadDefaultLimit;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record DefaultLimitResponse(RoadType roadType, Integer limitKmh, UUID updatedBy, Instant updatedAt) {

    public static DefaultLimitResponse from(RoadDefaultLimit limit) {
        return new DefaultLimitResponse(limit.roadType(), limit.limitKmh(), limit.updatedBy(), limit.updatedAt());
    }

    public record ListResponse(List<DefaultLimitResponse> limits) {
        public ListResponse {
            limits = List.copyOf(limits);
        }
    }
}