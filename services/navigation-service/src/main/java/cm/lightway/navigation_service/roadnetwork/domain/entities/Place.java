package cm.lightway.navigation_service.roadnetwork.domain.entities;

import cm.lightway.navigation_service.roadnetwork.domain.enums.PlaceType;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.InvalidPlaceDataException;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;

import java.time.Instant;
import java.util.UUID;

public record Place(
        UUID id,
        String osmType,
        long osmId,
        String name,
        String address,
        PlaceType type,
        GeoPoint position,
        Instant loadedAt,
        Instant expiresAt) {

    public Place {
        if (id == null || osmType == null || osmType.isBlank() || osmId <= 0
                || name == null || name.isBlank() || type == null || position == null
                || loadedAt == null || expiresAt == null || !expiresAt.isAfter(loadedAt)) {
            throw new InvalidPlaceDataException("Les données du lieu sont invalides");
        }
    }
}