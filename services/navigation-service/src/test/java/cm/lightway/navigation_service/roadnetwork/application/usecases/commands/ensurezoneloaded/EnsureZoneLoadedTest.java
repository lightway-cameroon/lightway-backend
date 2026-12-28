package cm.lightway.navigation_service.roadnetwork.application.usecases.commands.ensurezoneloaded;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSegment;
import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadZone;
import cm.lightway.navigation_service.roadnetwork.domain.entities.ZoneKey;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadZoneStatus;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.ZoneRefreshFailedException;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.RoadDataSource;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.RoadSegmentRepository;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.RoadZoneRepository;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnsureZoneLoadedTest {

    private static final Instant NOW = Instant.parse("2026-12-28T12:00:00Z");
    private static final GeoPoint POINT = GeoPoint.of(3.848, 11.502);
    private static final ZoneKey KEY = ZoneKey.from(POINT);
    private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);
    private static final Duration VALIDITY = Duration.ofDays(30);

    @Test
    void createsAndLoadsZoneWhenItDoesNotExist() {
        InMemoryRoadZoneRepository zones = new InMemoryRoadZoneRepository();
        InMemoryRoadSegmentRepository segments = new InMemoryRoadSegmentRepository();
        RoadSegment fetchedSegment = segment(UUID.randomUUID(), null, 101L);
        int[] sourceCalls = {0};
        RoadDataSource source = zoneKey -> {
            sourceCalls[0]++;
            assertEquals(KEY, zoneKey);
            return List.of(fetchedSegment);
        };

        EnsureZoneLoadedOutput output = useCase(zones, segments, source).execute(new EnsureZoneLoadedInput(POINT));

        RoadZone savedZone = zones.findByKey(KEY).orElseThrow();
        assertEquals(1, sourceCalls[0]);
        assertEquals(RoadZoneStatus.CHARGEE, output.zone().status());
        assertEquals(savedZone, output.zone());
        assertEquals(KEY, output.zone().key());
        assertEquals(NOW, output.zone().fetchedAt());
        assertEquals(NOW.plus(VALIDITY), output.zone().expiresAt());
        assertEquals(1, output.zone().segmentCount());
        assertEquals(output.zone().id(), segments.findByZoneId(output.zone().id()).getFirst().zoneId());
    }

    @Test
    void returnsValidLoadedZoneWithoutCallingDataSource() {
        InMemoryRoadZoneRepository zones = new InMemoryRoadZoneRepository();
        RoadZone existingZone = RoadZone.of(
                UUID.randomUUID(), KEY, RoadZoneStatus.CHARGEE, NOW.minus(Duration.ofDays(1)),
                NOW.plus(Duration.ofDays(1)), 4);
        zones.save(existingZone);
        InMemoryRoadSegmentRepository segments = new InMemoryRoadSegmentRepository();
        int[] sourceCalls = {0};
        RoadDataSource source = zoneKey -> {
            sourceCalls[0]++;
            return List.of();
        };

        EnsureZoneLoadedOutput output = useCase(zones, segments, source).execute(new EnsureZoneLoadedInput(POINT));

        assertSame(existingZone, output.zone());
        assertEquals(0, sourceCalls[0]);
    }

    @Test
    void refreshesExpiredZoneAndReplacesItsSegments() {
        InMemoryRoadZoneRepository zones = new InMemoryRoadZoneRepository();
        UUID zoneId = UUID.randomUUID();
        RoadZone expiredZone = RoadZone.of(
                zoneId, KEY, RoadZoneStatus.CHARGEE, NOW.minus(Duration.ofDays(31)), NOW, 1);
        zones.save(expiredZone);
        InMemoryRoadSegmentRepository segments = new InMemoryRoadSegmentRepository();
        RoadSegment oldSegment = segment(UUID.randomUUID(), zoneId, 201L);
        segments.save(oldSegment);
        RoadSegment fetchedSegment = segment(UUID.randomUUID(), null, 202L);
        int[] sourceCalls = {0};
        RoadDataSource source = zoneKey -> {
            sourceCalls[0]++;
            return List.of(fetchedSegment);
        };

        EnsureZoneLoadedOutput output = useCase(zones, segments, source).execute(new EnsureZoneLoadedInput(POINT));

        assertEquals(1, sourceCalls[0]);
        assertEquals(NOW, output.zone().fetchedAt());
        assertEquals(1, output.zone().segmentCount());
        List<RoadSegment> savedSegments = segments.findByZoneId(zoneId);
        assertEquals(1, savedSegments.size());
        assertEquals(fetchedSegment.id(), savedSegments.getFirst().id());
        assertFalse(savedSegments.stream().anyMatch(segment -> segment.id().equals(oldSegment.id())));
    }

    @Test
    void recordsFailedZoneAndRethrowsRefreshException() {
        InMemoryRoadZoneRepository zones = new InMemoryRoadZoneRepository();
        InMemoryRoadSegmentRepository segments = new InMemoryRoadSegmentRepository();
        ZoneRefreshFailedException failure = new ZoneRefreshFailedException("source unavailable");
        RoadDataSource source = zoneKey -> {
            throw failure;
        };

        ZoneRefreshFailedException thrown = assertThrows(ZoneRefreshFailedException.class,
                () -> useCase(zones, segments, source).execute(new EnsureZoneLoadedInput(POINT)));

        assertSame(failure, thrown);
        RoadZone failedZone = zones.findByKey(KEY).orElseThrow();
        assertEquals(RoadZoneStatus.ECHEC, failedZone.status());
        assertEquals(KEY, failedZone.key());
        assertEquals(0, failedZone.segmentCount());
        assertTrue(segments.findByZoneId(failedZone.id()).isEmpty());
    }

    private static EnsureZoneLoaded useCase(
            RoadZoneRepository zones,
            RoadSegmentRepository segments,
            RoadDataSource source) {
        return new EnsureZoneLoaded(zones, segments, source, CLOCK, VALIDITY);
    }

    private static RoadSegment segment(UUID id, UUID zoneId, long osmWayId) {
        return new RoadSegment(
                id,
                zoneId,
                osmWayId,
                List.of(GeoPoint.of(3.8, 11.5), GeoPoint.of(3.9, 11.6)),
                RoadType.PRIMAIRE,
                "Route",
                false,
                null,
                NOW);
    }

    private static final class InMemoryRoadZoneRepository implements RoadZoneRepository {

        private final Map<ZoneKey, RoadZone> zones = new HashMap<>();

        @Override
        public RoadZone save(RoadZone zone) {
            zones.put(zone.key(), zone);
            return zone;
        }

        @Override
        public Optional<RoadZone> findById(UUID id) {
            return zones.values().stream().filter(zone -> zone.id().equals(id)).findFirst();
        }

        @Override
        public Optional<RoadZone> findByKey(ZoneKey key) {
            return Optional.ofNullable(zones.get(key));
        }

        @Override
        public List<RoadZone> findAll() {
            return List.copyOf(zones.values());
        }
    }

    private static final class InMemoryRoadSegmentRepository implements RoadSegmentRepository {

        private final List<RoadSegment> segments = new ArrayList<>();

        @Override
        public RoadSegment save(RoadSegment segment) {
            segments.add(segment);
            return segment;
        }

        @Override
        public List<RoadSegment> saveAll(List<RoadSegment> newSegments) {
            newSegments.forEach(this::save);
            return List.copyOf(newSegments);
        }

        @Override
        public Optional<RoadSegment> findById(UUID id) {
            return segments.stream().filter(segment -> segment.id().equals(id)).findFirst();
        }

        @Override
        public List<RoadSegment> findByZoneId(UUID zoneId) {
            return segments.stream().filter(segment -> zoneId.equals(segment.zoneId())).toList();
        }

        @Override
        public void deleteByZoneId(UUID zoneId) {
            segments.removeIf(segment -> zoneId.equals(segment.zoneId()));
        }

        @Override
        public Optional<RoadSegment> findNearestWithin25Meters(GeoPoint point) {
            return Optional.empty();
        }
    }
}
