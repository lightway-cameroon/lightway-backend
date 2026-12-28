package cm.lightway.navigation_service.trip.application.event;

import java.time.Instant;
import java.util.UUID;

public record TripEnded(UUID tripId, UUID userId, Instant endedAt) {
}
