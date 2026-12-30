package cm.lightway.navigation_service.roadnetwork.application.usecases.commands.updatedefaultlimit;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadDefaultLimit;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.DefaultLimitAudit;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.DefaultLimitRepository;

import java.time.Clock;
import java.time.Instant;

public final class UpdateDefaultLimit {

    private final DefaultLimitRepository defaultLimitRepository;
    private final DefaultLimitAudit audit;
    private final Clock clock;

    public UpdateDefaultLimit(DefaultLimitRepository defaultLimitRepository, DefaultLimitAudit audit, Clock clock) {
        this.defaultLimitRepository = defaultLimitRepository;
        this.audit = audit;
        this.clock = clock;
    }

    public UpdateDefaultLimitOutput execute(UpdateDefaultLimitInput input) {
        RoadDefaultLimit limit = defaultLimitRepository.save(new RoadDefaultLimit(
                input.roadType(), input.limitKmh(), input.authorId(), Instant.now(clock)));
        audit.record(limit.roadType(), limit.limitKmh(), input.authorId());
        return new UpdateDefaultLimitOutput(limit);
    }
}