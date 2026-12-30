package cm.lightway.navigation_service.roadnetwork.infrastructure.api.requests;

import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record UpdateDefaultLimitRequest(
        @NotNull RoadType roadType,
        @NotNull @Min(5) @Max(130) Integer limitKmh) {
}