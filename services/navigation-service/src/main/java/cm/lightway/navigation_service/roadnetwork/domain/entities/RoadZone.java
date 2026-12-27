package cm.lightway.navigation_service.roadnetwork.domain.entities;

import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadZoneStatus;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.InvalidRoadDataException;
import cm.lightway.navigation_service.shared.domain.GeoPoint;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record RoadZone(
        UUID id,
        List<List<GeoPoint>> area,
        RoadZoneStatus status,
        Instant fetchedAt,
        Instant expiresAt,
        int segmentCount) {

    public RoadZone {
        if (area == null || area.isEmpty()) {
            throw new InvalidRoadDataException("La zone routière doit contenir au moins trois points");
        }
        area = area.stream().map(List::copyOf).toList();
        if (area.stream().anyMatch(ring -> ring.size() < 3)) {
            throw new InvalidRoadDataException("La zone routière doit contenir au moins trois points");
        }
        if (status == null) {
            throw new InvalidRoadDataException("Le statut de la zone routière est obligatoire");
        }
        if (segmentCount < 0) {
            throw new InvalidRoadDataException("Le nombre de tronçons ne peut pas être négatif");
        }
    }
}