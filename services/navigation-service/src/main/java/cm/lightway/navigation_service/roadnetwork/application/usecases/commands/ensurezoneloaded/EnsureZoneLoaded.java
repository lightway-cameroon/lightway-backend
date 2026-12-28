package cm.lightway.navigation_service.roadnetwork.application.usecases.commands.ensurezoneloaded;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSegment;
import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadZone;
import cm.lightway.navigation_service.roadnetwork.domain.entities.ZoneKey;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadZoneStatus;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.ZoneRefreshFailedException;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.RoadDataSource;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.RoadSegmentRepository;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.RoadZoneRepository;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class EnsureZoneLoaded implements ZoneLoading {

    private final RoadZoneRepository zoneRepository;
    private final RoadSegmentRepository segmentRepository;
    private final RoadDataSource roadDataSource;
    private final Clock clock;
    private final Duration validity;

    public EnsureZoneLoaded(
            RoadZoneRepository zoneRepository,
            RoadSegmentRepository segmentRepository,
            RoadDataSource roadDataSource,
            Clock clock,
            Duration validity) {
        this.zoneRepository = zoneRepository;
        this.segmentRepository = segmentRepository;
        this.roadDataSource = roadDataSource;
        this.clock = clock;
        this.validity = validity;
    }

    @Override
    public EnsureZoneLoadedOutput execute(EnsureZoneLoadedInput input) {
        GeoPoint point = input.point();
        ZoneKey key = ZoneKey.from(point);
        Instant now = clock.instant();
        RoadZone existingZone = zoneRepository.findByKey(key).orElse(null);

        if (isValid(existingZone, now)) {
            return new EnsureZoneLoadedOutput(existingZone);
        }

        UUID zoneId = existingZone == null ? UUID.randomUUID() : existingZone.id();
        List<RoadSegment> fetchedSegments;
        try {
            fetchedSegments = roadDataSource.fetchSegments(key);
        } catch (ZoneRefreshFailedException exception) {
            RoadZone failedZone = RoadZone.of(
                    zoneId,
                    key,
                    RoadZoneStatus.ECHEC,
                    existingZone == null ? null : existingZone.fetchedAt(),
                    existingZone == null ? null : existingZone.expiresAt(),
                    existingZone == null ? 0 : existingZone.segmentCount());
            zoneRepository.save(failedZone);
            throw exception;
        }

        segmentRepository.deleteByZoneId(zoneId);
        List<RoadSegment> segmentsForZone = fetchedSegments.stream()
                .map(segment -> withZoneId(segment, zoneId))
                .toList();
        segmentRepository.saveAll(segmentsForZone);

        RoadZone loadedZone = RoadZone.of(
                zoneId,
                key,
                RoadZoneStatus.CHARGEE,
                now,
                now.plus(validity),
                segmentsForZone.size());
        return new EnsureZoneLoadedOutput(zoneRepository.save(loadedZone));
    }

    private static boolean isValid(RoadZone zone, Instant now) {
        return zone != null
                && zone.status() == RoadZoneStatus.CHARGEE
                && zone.expiresAt() != null
                && zone.expiresAt().isAfter(now);
    }

    private static RoadSegment withZoneId(RoadSegment segment, UUID zoneId) {
        return new RoadSegment(
                segment.id(),
                zoneId,
                segment.osmWayId(),
                segment.geometry(),
                segment.roadType(),
                segment.name(),
                segment.oneWay(),
                segment.osmLimitKmh(),
                segment.fetchedAt());
    }
}
