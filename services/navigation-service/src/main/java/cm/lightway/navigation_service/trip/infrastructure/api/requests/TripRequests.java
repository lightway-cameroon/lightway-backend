package cm.lightway.navigation_service.trip.infrastructure.api.requests;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public final class TripRequests {
    private TripRequests() {
    }

    public record CreateTripRequest(UUID clientTripId, Instant startedAt) {
    }

    public record TripPointRequest(int seq, Instant recordedAt, double latitude, double longitude,
                                   Double speedKmh, Double accuracyM, Double headingDeg,
                                   Map<String, Double> extras) {
    }

    public record AddPointsRequest(java.util.List<TripPointRequest> points) {
    }

    public record EndTripRequest(Instant endedAt) {
    }

    public record SaveDestinationRequest(String label, String name, String address,
                                         String placeType, Double latitude, Double longitude) {
    }
}
