package cm.lightway.navigation_service.roadnetwork.infrastructure.services.speedlimit;

import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.ensurezoneloaded.EnsureZoneLoadedOutput;
import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.ensurezoneloaded.ZoneLoading;
import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadDefaultLimit;
import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSegment;
import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSpeedOverride;
import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadZone;
import cm.lightway.navigation_service.roadnetwork.domain.entities.SpeedLimitBatch;
import cm.lightway.navigation_service.roadnetwork.domain.entities.ZoneKey;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadZoneStatus;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.ZoneRefreshFailedException;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.DefaultLimitRepository;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.RoadSegmentRepository;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.SpeedOverrideRepository;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;
import cm.lightway.navigation_service.shared.domain.enums.Coverage;
import cm.lightway.navigation_service.shared.domain.enums.LimitSource;
import cm.lightway.navigation_service.shared.domain.enums.Reliability;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RoadSpeedLimitResolverTest {

    private static final Instant NOW = Instant.parse("2026-12-28T12:00:00Z");

    @Test
    void appliesAdminOsmAndDefaultPriorityAndPreservesInputOrder() {
        GeoPoint adminPoint = GeoPoint.of(3.848, 11.502);
        GeoPoint osmPoint = GeoPoint.of(3.849, 11.503);
        GeoPoint defaultPoint = GeoPoint.of(3.850, 11.504);
        RoadSegment adminSegment = segment(RoadType.PRIMAIRE, 50);
        RoadSegment osmSegment = segment(RoadType.SECONDAIRE, 70);
        RoadSegment defaultSegment = segment(RoadType.TERTIAIRE, null);
        InMemoryRoadSegmentRepository segments = new InMemoryRoadSegmentRepository();
        segments.put(adminPoint, adminSegment);
        segments.put(osmPoint, osmSegment);
        segments.put(defaultPoint, defaultSegment);

        InMemorySpeedOverrideRepository overrides = new InMemorySpeedOverrideRepository();
        overrides.add(override(adminSegment.id(), 40, true, NOW.minusSeconds(120)));
        overrides.add(override(adminSegment.id(), 60, true, NOW.minusSeconds(60)));
        overrides.add(override(adminSegment.id(), 90, false, NOW));
        InMemoryDefaultLimitRepository defaults = new InMemoryDefaultLimitRepository();
        defaults.add(new RoadDefaultLimit(RoadType.PRIMAIRE, 30, null, NOW));
        defaults.add(new RoadDefaultLimit(RoadType.SECONDAIRE, 40, null, NOW));
        defaults.add(new RoadDefaultLimit(RoadType.TERTIAIRE, 45, null, NOW));

        SpeedLimitBatch batch = resolver(input -> loaded(input.point()), segments, overrides, defaults)
                .resolve(List.of(adminPoint, osmPoint, defaultPoint));

        assertEquals(3, batch.limits().size());
        assertEquals(60, batch.limits().get(0).limitKmh());
        assertEquals(LimitSource.ADMIN, batch.limits().get(0).source());
        assertEquals(Reliability.ELEVEE, batch.limits().get(0).reliability());
        assertEquals(adminSegment.id().toString(), batch.limits().get(0).segmentId());
        assertEquals(adminSegment.roadType().name(), batch.limits().get(0).roadType());
        assertEquals(70, batch.limits().get(1).limitKmh());
        assertEquals(LimitSource.OSM, batch.limits().get(1).source());
        assertEquals(Reliability.MOYENNE, batch.limits().get(1).reliability());
        assertEquals(osmSegment.id().toString(), batch.limits().get(1).segmentId());
        assertEquals(45, batch.limits().get(2).limitKmh());
        assertEquals(LimitSource.DEFAUT, batch.limits().get(2).source());
        assertEquals(Reliability.FAIBLE, batch.limits().get(2).reliability());
        assertEquals(defaultSegment.id().toString(), batch.limits().get(2).segmentId());
        assertEquals(Coverage.COMPLETE, batch.coverage());
    }

    @Test
    void returnsUnknownForSegmentWithoutAnyLimit() {
        GeoPoint point = GeoPoint.of(3.848, 11.502);
        RoadSegment segment = segment(RoadType.NON_CLASSEE, null);
        InMemoryRoadSegmentRepository segments = new InMemoryRoadSegmentRepository();
        segments.put(point, segment);

        SpeedLimitBatch batch = resolver(input -> loaded(input.point()), segments,
                new InMemorySpeedOverrideRepository(), new InMemoryDefaultLimitRepository()).resolve(List.of(point));

        assertEquals(null, batch.limits().getFirst().limitKmh());
        assertEquals(LimitSource.INCONNUE, batch.limits().getFirst().source());
        assertEquals(Reliability.AUCUNE, batch.limits().getFirst().reliability());
        assertEquals(Coverage.PARTIELLE, batch.coverage());
    }

    @Test
    void returnsPartialCoverageWhenNoSegmentIsFound() {
        GeoPoint point = GeoPoint.of(3.848, 11.502);

        SpeedLimitBatch batch = resolver(input -> loaded(input.point()), new InMemoryRoadSegmentRepository(),
                new InMemorySpeedOverrideRepository(), new InMemoryDefaultLimitRepository()).resolve(List.of(point));

        assertEquals(1, batch.limits().size());
        assertEquals(null, batch.limits().getFirst().limitKmh());
        assertEquals(LimitSource.INCONNUE, batch.limits().getFirst().source());
        assertEquals(Coverage.PARTIELLE, batch.coverage());
    }

    @Test
    void resolvesOverridesOnlyOnceForThreePointsOnTheSameSegment() {
        GeoPoint first = GeoPoint.of(3.848, 11.502);
        GeoPoint second = GeoPoint.of(3.849, 11.503);
        GeoPoint third = GeoPoint.of(3.850, 11.504);
        RoadSegment sharedSegment = segment(RoadType.PRIMAIRE, null);
        InMemoryRoadSegmentRepository segments = new InMemoryRoadSegmentRepository();
        segments.put(first, sharedSegment);
        segments.put(second, sharedSegment);
        segments.put(third, sharedSegment);
        InMemorySpeedOverrideRepository overrides = new InMemorySpeedOverrideRepository();
        overrides.add(override(sharedSegment.id(), 60, true, NOW));

        SpeedLimitBatch batch = resolver(input -> loaded(input.point()), segments,
                overrides, new InMemoryDefaultLimitRepository()).resolve(List.of(first, second, third));

        assertEquals(3, batch.limits().size());
        assertEquals(1, overrides.activeLookupCount());
        assertEquals(List.of(60, 60, 60), batch.limits().stream().map(limit -> limit.limitKmh()).toList());
    }

    @Test
    void ignoresZoneRefreshFailureAndLoadsEachZoneOnlyOnce() {
        GeoPoint first = GeoPoint.of(3.848, 11.502);
        GeoPoint second = GeoPoint.of(3.849, 11.503);
        RoadSegment firstSegment = segment(RoadType.PRIMAIRE, 50);
        RoadSegment secondSegment = segment(RoadType.SECONDAIRE, 60);
        InMemoryRoadSegmentRepository segments = new InMemoryRoadSegmentRepository();
        segments.put(first, firstSegment);
        segments.put(second, secondSegment);
        int[] zoneLoads = {0};
        ZoneLoading failedLoader = input -> {
            zoneLoads[0]++;
            throw new ZoneRefreshFailedException("source unavailable");
        };

        SpeedLimitBatch batch = resolver(failedLoader, segments,
                new InMemorySpeedOverrideRepository(), new InMemoryDefaultLimitRepository()).resolve(List.of(first, second));

        assertEquals(1, zoneLoads[0]);
        assertEquals(2, batch.limits().size());
        assertEquals(50, batch.limits().get(0).limitKmh());
        assertEquals(60, batch.limits().get(1).limitKmh());
        assertEquals(Coverage.COMPLETE, batch.coverage());
    }

    private static RoadSpeedLimitResolver resolver(
            ZoneLoading zoneLoading,
            InMemoryRoadSegmentRepository segments,
            InMemorySpeedOverrideRepository overrides,
            InMemoryDefaultLimitRepository defaults) {
        return new RoadSpeedLimitResolver(zoneLoading, segments, overrides, defaults);
    }

    private static EnsureZoneLoadedOutput loaded(GeoPoint point) {
        return new EnsureZoneLoadedOutput(RoadZone.of(
                UUID.randomUUID(), ZoneKey.from(point), RoadZoneStatus.CHARGEE, NOW, NOW, 0));
    }

    private static RoadSegment segment(RoadType roadType, Integer osmLimitKmh) {
        return new RoadSegment(
                UUID.randomUUID(), null, 123L,
                List.of(GeoPoint.of(3.8, 11.5), GeoPoint.of(3.9, 11.6)),
                roadType, "Test road", false, osmLimitKmh, NOW);
    }

    private static RoadSpeedOverride override(UUID segmentId, int limitKmh, boolean active, Instant createdAt) {
        return new RoadSpeedOverride(
                UUID.randomUUID(), segmentId, limitKmh, active, "test", UUID.randomUUID(), createdAt);
    }

    private record Coordinates(double latitude, double longitude) {

        private static Coordinates from(GeoPoint point) {
            return new Coordinates(point.latitude(), point.longitude());
        }
    }

    private static final class InMemoryRoadSegmentRepository implements RoadSegmentRepository {

        private final Map<Coordinates, RoadSegment> nearestSegments = new HashMap<>();

        private void put(GeoPoint point, RoadSegment segment) {
            nearestSegments.put(Coordinates.from(point), segment);
        }

        @Override
        public RoadSegment save(RoadSegment segment) {
            return segment;
        }

        @Override
        public List<RoadSegment> saveAll(List<RoadSegment> segments) {
            return List.copyOf(segments);
        }

        @Override
        public Optional<RoadSegment> findById(UUID id) {
            return nearestSegments.values().stream().filter(segment -> segment.id().equals(id)).findFirst();
        }

        @Override
        public List<RoadSegment> findByZoneId(UUID zoneId) {
            return nearestSegments.values().stream().filter(segment -> zoneId.equals(segment.zoneId())).toList();
        }

        @Override
        public void deleteByZoneId(UUID zoneId) {
            nearestSegments.entrySet().removeIf(entry -> zoneId.equals(entry.getValue().zoneId()));
        }

        @Override
        public Optional<RoadSegment> findNearestWithin25Meters(GeoPoint point) {
            return Optional.ofNullable(nearestSegments.get(Coordinates.from(point)));
        }
    }

    private static final class InMemorySpeedOverrideRepository implements SpeedOverrideRepository {

        private final List<RoadSpeedOverride> overrides = new ArrayList<>();
        private int activeLookupCount;

        private void add(RoadSpeedOverride override) {
            overrides.add(override);
        }

        @Override
        public RoadSpeedOverride save(RoadSpeedOverride override) {
            overrides.add(override);
            return override;
        }

        @Override
        public Optional<RoadSpeedOverride> findById(UUID id) {
            return overrides.stream().filter(override -> override.id().equals(id)).findFirst();
        }

        @Override
        public List<RoadSpeedOverride> findBySegmentId(UUID segmentId) {
            return overrides.stream().filter(override -> override.segmentId().equals(segmentId)).toList();
        }

        @Override
        public Optional<RoadSpeedOverride> findActiveBySegmentId(UUID segmentId) {
            activeLookupCount++;
            return findBySegmentId(segmentId).stream()
                    .filter(RoadSpeedOverride::active)
                    .max(Comparator.comparing(RoadSpeedOverride::createdAt,
                            Comparator.nullsFirst(Comparator.naturalOrder())));
        }

        @Override
        public List<RoadSpeedOverride> findAll(Boolean active, int page, int size) {
            return overrides.stream()
                    .filter(override -> active == null || override.active() == active)
                    .skip((long) page * size)
                    .limit(size)
                    .toList();
        }

        @Override
        public long count(Boolean active) {
            return overrides.stream().filter(override -> active == null || override.active() == active).count();
        }

        private int activeLookupCount() {
            return activeLookupCount;
        }
    }

    private static final class InMemoryDefaultLimitRepository implements DefaultLimitRepository {

        private final Map<RoadType, RoadDefaultLimit> defaults = new HashMap<>();

        private void add(RoadDefaultLimit limit) {
            defaults.put(limit.roadType(), limit);
        }

        @Override
        public RoadDefaultLimit save(RoadDefaultLimit limit) {
            defaults.put(limit.roadType(), limit);
            return limit;
        }

        @Override
        public Optional<RoadDefaultLimit> findByRoadType(RoadType roadType) {
            return Optional.ofNullable(defaults.get(roadType));
        }

        @Override
        public List<RoadDefaultLimit> findAll() {
            return List.copyOf(defaults.values());
        }
    }
}
