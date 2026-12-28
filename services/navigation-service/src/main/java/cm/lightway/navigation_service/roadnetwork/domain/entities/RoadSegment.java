package cm.lightway.navigation_service.roadnetwork.domain.entities;

import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.InvalidRoadDataException;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record RoadSegment(
        UUID id,
        UUID zoneId,
        long osmWayId,
        List<GeoPoint> geometry,
        RoadType roadType,
        String name,
        boolean oneWay,
        Integer osmLimitKmh,
        Instant fetchedAt) {

    public RoadSegment {
        if (geometry == null) {
            throw new InvalidRoadDataException("Un tronçon routier doit contenir au moins deux points");
        }
        geometry = List.copyOf(geometry);
        if (geometry.size() < 2) {
            throw new InvalidRoadDataException("Un tronçon routier doit contenir au moins deux points");
        }
        if (roadType == null) {
            throw new InvalidRoadDataException("Le type de route est obligatoire");
        }
        if (osmLimitKmh != null && osmLimitKmh <= 0) {
            throw new InvalidRoadDataException("La limite de vitesse doit être supérieure à zéro");
        }
    }
}
