package cm.lightway.navigation_service.roadnetwork.infrastructure.api.requests;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateSpeedLimitOverrideRequest(
        @NotNull @Min(5) @Max(130) Integer limitKmh,
        @Size(max = 500) String reason) {
}