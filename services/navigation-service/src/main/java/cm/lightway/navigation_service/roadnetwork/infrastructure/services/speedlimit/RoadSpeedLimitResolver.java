package cm.lightway.navigation_service.roadnetwork.infrastructure.services.speedlimit;

import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.ensurezoneloaded.EnsureZoneLoadedInput;
import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.ensurezoneloaded.ZoneLoading;
import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadDefaultLimit;
import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSegment;
import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSpeedOverride;
import cm.lightway.navigation_service.roadnetwork.domain.entities.SpeedLimit;
import cm.lightway.navigation_service.roadnetwork.domain.entities.SpeedLimitBatch;
import cm.lightway.navigation_service.roadnetwork.domain.entities.ZoneKey;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.ZoneRefreshFailedException;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.DefaultLimitRepository;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.RoadSegmentRepository;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.SpeedLimitResolver;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.SpeedOverrideRepository;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;
import cm.lightway.navigation_service.shared.domain.enums.Coverage;
import cm.lightway.navigation_service.shared.domain.enums.LimitSource;
import cm.lightway.navigation_service.shared.domain.enums.Reliability;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Component
@ConditionalOnProperty(name = "navigation.speed-limit.stub", havingValue = "false")
public class RoadSpeedLimitResolver implements SpeedLimitResolver {

    private static final Reliability ADMIN_RELIABILITY = Reliability.ELEVEE;
    private static final Reliability OSM_RELIABILITY = Reliability.MOYENNE;
    private static final Reliability DEFAULT_RELIABILITY = Reliability.FAIBLE;

    private final ZoneLoading zoneLoading;
    private final RoadSegmentRepository segmentRepository;
    private final SpeedOverrideRepository speedOverrideRepository;
    private final DefaultLimitRepository defaultLimitRepository;

    public RoadSpeedLimitResolver(
            ZoneLoading zoneLoading,
            RoadSegmentRepository segmentRepository,
            SpeedOverrideRepository speedOverrideRepository,
            DefaultLimitRepository defaultLimitRepository) {
        this.zoneLoading = zoneLoading;
        this.segmentRepository = segmentRepository;
        this.speedOverrideRepository = speedOverrideRepository;
        this.defaultLimitRepository = defaultLimitRepository;
    }

    @Override
    public SpeedLimitBatch resolve(List<GeoPoint> points) {
        Map<ZoneKey, GeoPoint> firstPointByZone = new LinkedHashMap<>();
        for (GeoPoint point : points) {
            firstPointByZone.putIfAbsent(ZoneKey.from(point), point);
        }
        firstPointByZone.values().forEach(this::loadZoneSafely);

        Map<UUID, SpeedLimit> limitsBySegmentId = new HashMap<>();
        Map<RoadType, Optional<RoadDefaultLimit>> defaultLimitsByRoadType = new HashMap<>();
        List<SpeedLimit> limits = new ArrayList<>(points.size());
        for (GeoPoint point : points) {
            Optional<RoadSegment> segment = segmentRepository.findNearestWithin25Meters(point);
            limits.add(segment.map(value -> limitsBySegmentId.computeIfAbsent(value.id(), id ->
                            resolveSegmentLimit(value, defaultLimitsByRoadType)))
                    .orElseGet(SpeedLimit::unknown));
        }

        Coverage coverage = limits.stream().allMatch(limit -> limit.limitKmh() != null)
                ? Coverage.COMPLETE
                : Coverage.PARTIELLE;
        return new SpeedLimitBatch(limits, coverage);
    }

    private void loadZoneSafely(GeoPoint point) {
        try {
            zoneLoading.execute(new EnsureZoneLoadedInput(point));
        } catch (ZoneRefreshFailedException ignored) {
            // Existing segments can still resolve limits when a refresh fails.
        }
    }

    private SpeedLimit resolveSegmentLimit(
            RoadSegment segment,
            Map<RoadType, Optional<RoadDefaultLimit>> defaultLimitsByRoadType) {
        Optional<RoadSpeedOverride> override = speedOverrideRepository.findActiveBySegmentId(segment.id()).stream()
                .filter(RoadSpeedOverride::active)
                .max(Comparator.comparing(RoadSpeedOverride::createdAt,
                        Comparator.nullsFirst(Comparator.<Instant>naturalOrder())));
        if (override.isPresent()) {
            return limit(override.get().limitKmh(), LimitSource.ADMIN, ADMIN_RELIABILITY, segment);
        }
        if (segment.osmLimitKmh() != null) {
            return limit(segment.osmLimitKmh(), LimitSource.OSM, OSM_RELIABILITY, segment);
        }

        Optional<RoadDefaultLimit> defaultLimit = defaultLimitsByRoadType.computeIfAbsent(
                segment.roadType(), defaultLimitRepository::findByRoadType);
        return defaultLimit.map(value -> limit(
                        value.limitKmh(), LimitSource.DEFAUT, DEFAULT_RELIABILITY, segment))
                .orElseGet(SpeedLimit::unknown);
    }

    private static SpeedLimit limit(
            Integer limitKmh,
            LimitSource source,
            Reliability reliability,
            RoadSegment segment) {
        return new SpeedLimit(limitKmh, source, reliability, segment.id().toString(), segment.roadType().name());
    }
}
