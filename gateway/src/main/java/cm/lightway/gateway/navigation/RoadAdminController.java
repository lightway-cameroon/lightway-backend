package cm.lightway.gateway.navigation;

import cm.lightway.gateway.common.CallerToken;
import cm.lightway.gateway.navigation.RoadAdminModels.*;
import java.util.List;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.client.RestClient;

@Controller
public class RoadAdminController {
    private final RestClient navigation;

    public RoadAdminController(@Qualifier("navigationRestClient") RestClient navigation) {
        this.navigation = navigation;
    }

    @QueryMapping
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public SearchSegmentsResult adminRoadSegments(
        @Argument Double lat,
        @Argument Double lon,
        @Argument String name,
        @Argument RoadType roadType,
        @Argument Integer page,
        @Argument Integer size) {
        return navigation.get().uri(builder -> {
                builder.path("/admin/navigation/segments")
                    .queryParam("page", Math.max(0, page == null ? 0 : page))
                    .queryParam("size", clamp(size == null ? 50 : size));
                if (lat != null) builder.queryParam("lat", lat);
                if (lon != null) builder.queryParam("lon", lon);
                if (name != null && !name.isBlank()) builder.queryParam("name", name);
                if (roadType != null) builder.queryParam("roadType", roadType.name());
                return builder.build();
            })
            .header("Authorization", CallerToken.bearer())
            .retrieve()
            .body(SearchSegmentsResult.class);
    }

    @QueryMapping
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public UnreliableSegmentsResult adminUnreliableSegments(
        @Argument RoadType roadType,
        @Argument Integer page,
        @Argument Integer size) {
        return navigation.get().uri(builder -> {
                builder.path("/admin/navigation/segments/unreliable")
                    .queryParam("page", Math.max(0, page == null ? 0 : page))
                    .queryParam("size", clamp(size == null ? 20 : size));
                if (roadType != null) builder.queryParam("roadType", roadType.name());
                return builder.build();
            })
            .header("Authorization", CallerToken.bearer())
            .retrieve()
            .body(UnreliableSegmentsResult.class);
    }

    @QueryMapping
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public SpeedLimitOverridePage adminSpeedLimitOverrides(
        @Argument Boolean active,
        @Argument Integer page,
        @Argument Integer size) {
        return navigation.get().uri(builder -> {
                builder.path("/admin/navigation/speed-limits")
                    .queryParam("page", Math.max(0, page == null ? 0 : page))
                    .queryParam("size", clamp(size == null ? 50 : size));
                if (active != null) builder.queryParam("active", active);
                return builder.build();
            })
            .header("Authorization", CallerToken.bearer())
            .retrieve()
            .body(SpeedLimitOverridePage.class);
    }

    @QueryMapping
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public List<RoadDefaultLimit> adminDefaultLimits() {
        DefaultLimitListRest response = navigation.get()
            .uri("/admin/navigation/default-limits")
            .header("Authorization", CallerToken.bearer())
            .retrieve()
            .body(DefaultLimitListRest.class);
        return response == null || response.limits() == null ? List.of() : response.limits();
    }

    @MutationMapping
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public SpeedLimitOverride createSpeedLimitOverride(@Argument CreateSpeedLimitOverrideInput input) {
        return navigation.post()
            .uri("/admin/navigation/speed-limits")
            .header("Authorization", CallerToken.bearer())
            .body(input)
            .retrieve()
            .body(SpeedLimitOverride.class);
    }

    @MutationMapping
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public SpeedLimitOverride updateSpeedLimitOverride(
        @Argument String id,
        @Argument UpdateSpeedLimitOverrideInput input) {
        return navigation.put()
            .uri("/admin/navigation/speed-limits/{id}", id)
            .header("Authorization", CallerToken.bearer())
            .body(input)
            .retrieve()
            .body(SpeedLimitOverride.class);
    }

    @MutationMapping
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public SpeedLimitOverride deactivateSpeedLimitOverride(@Argument String id) {
        return navigation.post()
            .uri("/admin/navigation/speed-limits/{id}/deactivate", id)
            .header("Authorization", CallerToken.bearer())
            .retrieve()
            .body(SpeedLimitOverride.class);
    }

    @MutationMapping
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public RoadDefaultLimit updateDefaultLimit(@Argument UpdateDefaultLimitInput input) {
        return navigation.put()
            .uri("/admin/navigation/default-limits")
            .header("Authorization", CallerToken.bearer())
            .body(input)
            .retrieve()
            .body(RoadDefaultLimit.class);
    }

    private static int clamp(int size) {
        return Math.min(Math.max(1, size), 100);
    }
}
