package cm.lightway.navigation_service.roadnetwork.domain.entities;

import cm.lightway.navigation_service.roadnetwork.domain.exceptions.InvalidRoadDataException;

import java.time.Instant;
import java.util.UUID;

public record RoadSetting(String key, String value, UUID updatedBy, Instant updatedAt) {

    public RoadSetting {
        if (key == null || key.isBlank()) {
            throw new InvalidRoadDataException("La clé du paramètre routier est obligatoire");
        }
        if (value == null) {
            throw new InvalidRoadDataException("La valeur du paramètre routier est obligatoire");
        }
    }
}