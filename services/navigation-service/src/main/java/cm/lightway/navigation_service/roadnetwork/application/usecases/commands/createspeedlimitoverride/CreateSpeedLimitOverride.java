package cm.lightway.navigation_service.roadnetwork.application.usecases.commands.createspeedlimitoverride;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSpeedOverride;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.SegmentNotFoundException;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.RoadSegmentRepository;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.SpeedOverrideAudit;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.SpeedOverrideRepository;

import java.time.Clock;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public final class CreateSpeedLimitOverride {

    private final SpeedOverrideRepository overrideRepository;
    private final RoadSegmentRepository segmentRepository;
    private final SpeedOverrideAudit audit;
    private final Clock clock;

    public CreateSpeedLimitOverride(
            SpeedOverrideRepository overrideRepository,
            RoadSegmentRepository segmentRepository,
            SpeedOverrideAudit audit,
            Clock clock) {
        this.overrideRepository = overrideRepository;
        this.segmentRepository = segmentRepository;
        this.audit = audit;
        this.clock = clock;
    }

    public CreateSpeedLimitOverrideOutput execute(CreateSpeedLimitOverrideInput input) {
        if (segmentRepository.findById(input.segmentId()).isEmpty()) {
            throw new SegmentNotFoundException();
        }

        RoadSpeedOverride override = overrideRepository.save(new RoadSpeedOverride(
                UUID.randomUUID(), input.segmentId(), input.limitKmh(), true, input.reason(),
                input.authorId(), Instant.now(clock)));
        audit.record("SPEED_LIMIT_OVERRIDE_CREATED", override.id(), input.authorId(),
                Map.of("segmentId", override.segmentId().toString(), "limitKmh", override.limitKmh()));
        return new CreateSpeedLimitOverrideOutput(override);
    }
}