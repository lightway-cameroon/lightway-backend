package cm.lightway.navigation_service.roadnetwork.application.usecases.commands.updatespeedlimitoverride;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSpeedOverride;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.SegmentNotFoundException;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.SpeedLimitOverrideNotFoundException;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.RoadSegmentRepository;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.SpeedOverrideAudit;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.SpeedOverrideRepository;

import java.util.Map;

public final class UpdateSpeedLimitOverride {

    private final SpeedOverrideRepository overrideRepository;
    private final RoadSegmentRepository segmentRepository;
    private final SpeedOverrideAudit audit;

    public UpdateSpeedLimitOverride(
            SpeedOverrideRepository overrideRepository,
            RoadSegmentRepository segmentRepository,
            SpeedOverrideAudit audit) {
        this.overrideRepository = overrideRepository;
        this.segmentRepository = segmentRepository;
        this.audit = audit;
    }

    public UpdateSpeedLimitOverrideOutput execute(UpdateSpeedLimitOverrideInput input) {
        RoadSpeedOverride existing = overrideRepository.findById(input.id())
                .orElseThrow(() -> new SpeedLimitOverrideNotFoundException(input.id()));
        if (segmentRepository.findById(existing.segmentId()).isEmpty()) {
            throw new SegmentNotFoundException();
        }

        RoadSpeedOverride updated = overrideRepository.save(new RoadSpeedOverride(
                existing.id(), existing.segmentId(), input.limitKmh(), existing.active(), input.reason(),
                existing.createdBy(), existing.createdAt()));
        audit.record("SPEED_LIMIT_OVERRIDE_UPDATED", updated.id(), input.authorId(),
                Map.of("limitKmh", updated.limitKmh(), "active", updated.active()));
        return new UpdateSpeedLimitOverrideOutput(updated);
    }
}