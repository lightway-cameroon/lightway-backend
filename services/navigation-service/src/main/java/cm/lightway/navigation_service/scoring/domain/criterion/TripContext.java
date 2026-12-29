package cm.lightway.navigation_service.scoring.domain.criterion;

import java.time.Instant;
import java.util.UUID;

public record TripContext(UUID tripId, Instant startedAt, Instant endedAt) {
}
