package cm.lightway.navigation_service.shared.application;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Contrat (b) : lecture d'un trajet et de ses positions, sans exposer le module trip.
 */
public interface TripPositionsLookup {

    Optional<TripSnapshot> findTrip(UUID tripId);

    List<TripPosition> positions(UUID tripId);

    /** Identifiants des trajets terminés, pour un recalcul par lot. */
    List<UUID> endedTripIds();

    record TripSnapshot(
            UUID tripId,
            UUID userId,
            String status,
            Instant startedAt,
            Instant endedAt
    ) {
    }

    record TripPosition(
            int seq,
            Instant recordedAt,
            double latitude,
            double longitude,
            Double speedKmh,
            Double accuracyM,
            Double headingDeg,
            Map<String, Double> extras
    ) {
        public TripPosition {
            extras = extras == null ? Map.of() : Map.copyOf(extras);
        }
    }
}
