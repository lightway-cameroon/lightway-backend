package cm.lightway.navigation_service.roadnetwork.application.usecases.commands.deactivatespeedlimitoverride;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSpeedOverride;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.SpeedLimitOverrideNotFoundException;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.SpeedOverrideAudit;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.SpeedOverrideRepository;

import java.util.Map;

public final class DeactivateSpeedLimitOverride {

    private final SpeedOverrideRepository overrideRepository;
    private final SpeedOverrideAudit audit;

    public DeactivateSpeedLimitOverride(SpeedOverrideRepository overrideRepository, SpeedOverrideAudit audit) {
        this.overrideRepository = overrideRepository;
        this.audit = audit;
    }

    public DeactivateSpeedLimitOverrideOutput execute(DeactivateSpeedLimitOverrideInput input) {
        RoadSpeedOverride existing = overrideRepository.findById(input.id())
                .orElseThrow(() -> new SpeedLimitOverrideNotFoundException(input.id()));
        RoadSpeedOverride deactivated = new RoadSpeedOverride(
                existing.id(), existing.segmentId(), existing.limitKmh(), false, existing.reason(),
                existing.createdBy(), existing.createdAt());
        deactivated = overrideRepository.save(deactivated);
        audit.record("SPEED_LIMIT_OVERRIDE_DEACTIVATED", deactivated.id(), input.authorId(),
                Map.of("active", false));
        return new DeactivateSpeedLimitOverrideOutput(deactivated);
    }
}