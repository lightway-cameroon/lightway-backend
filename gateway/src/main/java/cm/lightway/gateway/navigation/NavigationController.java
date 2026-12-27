package cm.lightway.gateway.navigation;

import cm.lightway.gateway.common.CallerToken;
import cm.lightway.gateway.navigation.NavigationModels.*;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.client.RestClient;

@Controller
public class NavigationController {
    private final RestClient navigation;

    public NavigationController(@Qualifier("navigationRestClient") RestClient navigation) {
        this.navigation = navigation;
    }

    @QueryMapping
    @PreAuthorize("hasRole('CONDUCTEUR')")
    public List<Trip> myTrips() {
        return navigation.get().uri("/navigation/trips")
            .header("Authorization", CallerToken.bearer())
            .retrieve().body(new ParameterizedTypeReference<List<Trip>>() {});
    }

    @QueryMapping
    @PreAuthorize("hasRole('CONDUCTEUR')")
    public TripDetail trip(@Argument String tripId) {
        TripDetailRest response = navigation.get()
            .uri("/navigation/trips/{tripId}", tripId)
            .header("Authorization", CallerToken.bearer())
            .retrieve().body(TripDetailRest.class);
        return new TripDetail(response.trip(), response.facts(), response.averageScore());
    }

    @QueryMapping
    @PreAuthorize("hasRole('CONDUCTEUR')")
    public List<TripPoint> myTripPoints(
        @Argument String tripId,
        @Argument Integer page,
        @Argument Integer size) {
        List<PointRest> response = navigation.get().uri(builder -> builder
                .path("/navigation/trips/{tripId}/points")
                .queryParam("page", Math.max(0, page == null ? 0 : page))
                .queryParam("size", Math.min(Math.max(1, size == null ? 1000 : size), 1000))
                .build(tripId))
            .header("Authorization", CallerToken.bearer())
            .retrieve().body(new ParameterizedTypeReference<List<PointRest>>() {});
        return response.stream().map(TripPoint::from).toList();
    }

    @QueryMapping
    @PreAuthorize("hasRole('CONDUCTEUR')")
    public List<Destination> mySavedDestinations() {
        return navigation.get().uri("/navigation/destinations")
            .header("Authorization", CallerToken.bearer())
            .retrieve().body(new ParameterizedTypeReference<List<Destination>>() {});
    }

    @MutationMapping
    @PreAuthorize("hasRole('CONDUCTEUR')")
    public Trip startTrip(@Argument String clientTripId, @Argument String startedAt) {
        return navigation.post().uri("/navigation/trips")
            .header("Authorization", CallerToken.bearer())
            .body(new CreateTripRequest(clientTripId, startedAt))
            .retrieve().body(Trip.class);
    }

    @MutationMapping
    @PreAuthorize("hasRole('CONDUCTEUR')")
    public AddPointsResponse addTripPoints(
        @Argument String tripId,
        @Argument List<PointInput> points) {
        List<TripPointRequest> upstreamPoints = points.stream()
            .map(point -> new TripPointRequest(
                point.seq(),
                point.recordedAt(),
                point.latitude(),
                point.longitude(),
                point.speedKmh(),
                point.accuracyM(),
                point.headingDeg(),
                toExtras(point.extras())))
            .toList();
        return navigation.post().uri("/navigation/trips/{tripId}/points", tripId)
            .header("Authorization", CallerToken.bearer())
            .body(new AddTripPointsRequest(upstreamPoints))
            .retrieve().body(AddPointsResponse.class);
    }

    @MutationMapping
    @PreAuthorize("hasRole('CONDUCTEUR')")
    public EndTripResponse endTrip(@Argument String tripId, @Argument String endedAt) {
        return navigation.post().uri("/navigation/trips/{tripId}/end", tripId)
            .header("Authorization", CallerToken.bearer())
            .body(new EndTripRequest(endedAt))
            .retrieve().body(EndTripResponse.class);
    }

    @MutationMapping
    @PreAuthorize("hasRole('CONDUCTEUR')")
    public Trip cancelTrip(@Argument String tripId) {
        return navigation.post().uri("/navigation/trips/{tripId}/cancel", tripId)
            .header("Authorization", CallerToken.bearer())
            .retrieve().body(Trip.class);
    }

    @MutationMapping
    @PreAuthorize("hasRole('CONDUCTEUR')")
    public Destination saveDestination(@Argument DestinationInput input) {
        SaveDestinationRequest request = new SaveDestinationRequest(
            input.label(), input.name(), input.address(), input.placeType(),
            input.latitude(), input.longitude());
        return navigation.post().uri("/navigation/destinations")
            .header("Authorization", CallerToken.bearer())
            .body(request)
            .retrieve().body(Destination.class);
    }

    @MutationMapping
    @PreAuthorize("hasRole('CONDUCTEUR')")
    public boolean deleteSavedDestination(@Argument String destinationId) {
        navigation.delete().uri("/navigation/destinations/{destinationId}", destinationId)
            .header("Authorization", CallerToken.bearer())
            .retrieve().toBodilessEntity();
        return true;
    }

    @QueryMapping
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public TripPage adminTrips(
        @Argument Integer page,
        @Argument Integer size,
        @Argument String userId,
        @Argument TripStatus status) {
        return navigation.get().uri(builder -> {
                builder.path("/admin/navigation/trips")
                    .queryParam("page", Math.max(0, page == null ? 0 : page))
                    .queryParam("size", clamp(size == null ? 20 : size));
                if (userId != null && !userId.isBlank()) builder.queryParam("userId", userId);
                if (status != null) builder.queryParam("status", status.name());
                return builder.build();
            })
            .header("Authorization", CallerToken.bearer())
            .retrieve().body(new ParameterizedTypeReference<TripPage>() {});
    }

    @QueryMapping
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public TripDetail adminTrip(@Argument String tripId) {
        TripDetailRest response = navigation.get()
            .uri("/admin/navigation/trips/{tripId}", tripId)
            .header("Authorization", CallerToken.bearer())
            .retrieve().body(TripDetailRest.class);
        return new TripDetail(response.trip(), response.facts(), response.averageScore());
    }

    private static Map<String, Double> toExtras(List<MeasurementInput> extras) {
        if (extras == null || extras.isEmpty()) return Map.of();
        java.util.Map<String, Double> values = new java.util.LinkedHashMap<>();
        for (MeasurementInput extra : extras) {
            if (extra.name() == null || extra.name().isBlank()) {
                throw new IllegalArgumentException("Le nom d'une mesure est obligatoire");
            }
            if (values.putIfAbsent(extra.name(), extra.value()) != null) {
                throw new IllegalArgumentException("Le nom d'une mesure ne peut pas être dupliqué");
            }
        }
        return Map.copyOf(values);
    }

    private static int clamp(int size) {
        return Math.min(Math.max(1, size), 100);
    }
}
