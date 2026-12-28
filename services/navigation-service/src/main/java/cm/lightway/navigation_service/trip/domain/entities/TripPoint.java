package cm.lightway.navigation_service.trip.domain.entities;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record TripPoint(UUID id, UUID tripId, int seq, Instant recordedAt,
                        double latitude, double longitude, Double speedKmh,
                        Double accuracyM, Double headingDeg, Map<String, Double> extras) {
    public TripPoint {
        extras = extras == null ? Map.of() : Map.copyOf(extras);
    }
}
