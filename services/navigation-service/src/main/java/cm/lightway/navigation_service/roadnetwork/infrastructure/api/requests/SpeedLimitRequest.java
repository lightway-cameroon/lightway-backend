package cm.lightway.navigation_service.roadnetwork.infrastructure.api.requests;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record SpeedLimitRequest(@NotEmpty List<@Valid Point> points) {

    public record Point(@NotNull Double latitude, @NotNull Double longitude, Double headingDeg) {
    }
}
