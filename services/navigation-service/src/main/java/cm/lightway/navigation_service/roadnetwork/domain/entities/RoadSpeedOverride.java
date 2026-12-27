package cm.lightway.navigation_service.roadnetwork.domain.entities;

import cm.lightway.navigation_service.roadnetwork.domain.exceptions.InvalidRoadDataException;

import java.time.Instant;
import java.util.UUID;

public record RoadSpeedOverride(
        UUID id,
        UUID segmentId,
        Integer limitKmh,
        boolean active,
        String reason,
        UUID createdBy,
        Instant createdAt) {

    public RoadSpeedOverride {
        if (limitKmh == null || limitKmh <= 0) {
            throw new InvalidRoadDataException("La limite de vitesse doit être supérieure à zéro");
        }
    }
}