package cm.lightway.navigation_service.trip.infrastructure.persistence;

import cm.lightway.navigation_service.trip.domain.entities.AuditLog;
import cm.lightway.navigation_service.trip.domain.entities.SavedDestination;
import cm.lightway.navigation_service.trip.domain.entities.Trip;
import cm.lightway.navigation_service.trip.domain.entities.TripPoint;
import cm.lightway.navigation_service.trip.domain.enums.TripStatus;
import cm.lightway.navigation_service.trip.domain.repositories.AuditLogRepository;
import cm.lightway.navigation_service.trip.domain.repositories.SavedDestinationRepository;
import cm.lightway.navigation_service.trip.domain.repositories.TripPointRepository;
import cm.lightway.navigation_service.trip.domain.repositories.TripRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class TripPersistenceTest {
    @Autowired
    private TripRepository trips;
    @Autowired
    private TripPointRepository points;
    @Autowired
    private SavedDestinationRepository destinations;
    @Autowired
    private AuditLogRepository auditLogs;

    @Test
    void persistenceAdaptersMapDomainObjectsToStoredModels() {
        UUID userId = UUID.randomUUID();
        UUID tripId = UUID.randomUUID();
        Instant startedAt = Instant.parse("2026-12-28T08:00:00Z");
        Trip trip = trips.save(new Trip(tripId, UUID.randomUUID(), userId, startedAt));
        points.save(new TripPoint(UUID.randomUUID(), tripId, 1, startedAt.plusSeconds(1),
                3.86, 11.51, 20.0, 5.0, 180.0, Map.of("source", 1.0)));
        SavedDestination destination = destinations.save(new SavedDestination(
                UUID.randomUUID(), userId, "Home", "House", "Address", "home",
                3.86, 11.51));
        auditLogs.append(new AuditLog(UUID.randomUUID(), "TRIP_CREATED", "TRIP",
                tripId.toString(), userId, Map.of("source", "mobile")));

        Trip persisted = trips.findByIdAndUserId(tripId, userId).orElseThrow();
        var persistedPoint = points.findByTripIdOrderBySeqAsc(tripId, 0, 10).getFirst();
        var persistedDestination = destinations.findByIdAndUserId(
                destination.getId(), userId).orElseThrow();
        var search = trips.searchForAdministration(userId, TripStatus.EN_COURS, 0, 10);

        assertEquals(startedAt, persisted.getStartedAt());
        assertEquals(TripStatus.EN_COURS, persisted.getStatus());
        assertEquals(tripId, persistedPoint.tripId());
        assertEquals(Map.of("source", 1.0), persistedPoint.extras());
        assertEquals("Home", persistedDestination.getLabel());
        assertTrue(search.content().stream().anyMatch(item -> item.getId().equals(tripId)));
    }
}
