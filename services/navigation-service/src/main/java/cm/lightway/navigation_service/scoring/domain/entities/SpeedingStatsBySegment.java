package cm.lightway.navigation_service.scoring.domain.entities;

import java.util.UUID;

/**
 * Statistiques d'excès de vitesse agrégées par tronçon.
 * Totaux seulement, jamais la trace d'un conducteur individuel.
 */
public record SpeedingStatsBySegment(
        UUID segmentId,
        String segmentName,
        long totalSpeedingEvents,
        double averageExcessKmh,
        double maxExcessKmh,
        long affectedTripsCount
) {
}
