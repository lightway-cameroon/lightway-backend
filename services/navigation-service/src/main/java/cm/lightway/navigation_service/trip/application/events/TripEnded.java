package cm.lightway.navigation_service.trip.application.events;

import java.time.Instant;
import java.util.UUID;

public record TripEnded(UUID tripId, UUID userId, Instant endedAt) {
}
