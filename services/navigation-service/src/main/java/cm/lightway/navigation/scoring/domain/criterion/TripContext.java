package cm.lightway.navigation.scoring.domain.criterion;

import java.time.Instant;
import java.util.UUID;

public record TripContext(
        UUID tripId,
        Instant startedAt,
        Instant endedAt
) {
}
