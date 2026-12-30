package cm.lightway.navigation_service.roadnetwork.domain.entities;

import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.InvalidRoadDataException;

import java.time.Instant;
import java.util.UUID;

public record RoadDefaultLimit(RoadType roadType, Integer limitKmh, UUID updatedBy, Instant updatedAt) {

    public RoadDefaultLimit {
        if (roadType == null) {
            throw new InvalidRoadDataException("Le type de route est obligatoire");
        }
        if (limitKmh == null || limitKmh < 5 || limitKmh > 130) {
            throw new InvalidRoadDataException("La limite de vitesse doit être comprise entre 5 et 130 km/h");
        }
    }
}