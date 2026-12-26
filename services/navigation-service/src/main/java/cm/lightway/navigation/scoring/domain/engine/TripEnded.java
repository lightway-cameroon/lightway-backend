package cm.lightway.navigation.scoring.domain.engine;

import java.time.Instant;
import java.util.UUID;

/**
 * Contrat (c) : événement interne émis après la fin d'un trajet.
 */
public record TripEnded(
        UUID tripId,
        UUID userId,
        Instant endedAt
) {
}
