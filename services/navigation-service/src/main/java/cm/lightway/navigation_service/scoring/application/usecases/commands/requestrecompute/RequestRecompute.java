package cm.lightway.navigation_service.scoring.application.usecases.commands.requestrecompute;

import cm.lightway.navigation_service.scoring.domain.entities.RecomputeJob;
import cm.lightway.navigation_service.scoring.domain.enums.RecomputeJobStatus;
import cm.lightway.navigation_service.scoring.domain.exception.InvalidRulesVersionException;
import cm.lightway.navigation_service.scoring.domain.exception.RulesVersionNotFoundException;
import cm.lightway.navigation_service.scoring.domain.repositories.RecomputeJobRepository;
import cm.lightway.navigation_service.scoring.domain.repositories.RulesVersionAudit;
import cm.lightway.navigation_service.scoring.domain.repositories.RulesVersionRepository;
import cm.lightway.navigation_service.shared.application.TripPositionsLookup;

import java.time.Clock;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class RequestRecompute {

    private final RulesVersionRepository rulesVersions;
    private final RecomputeJobRepository jobs;
    private final TripPositionsLookup trips;
    private final RulesVersionAudit audit;
    private final Clock clock;

    public RequestRecompute(
            RulesVersionRepository rulesVersions,
            RecomputeJobRepository jobs,
            TripPositionsLookup trips,
            RulesVersionAudit audit,
            Clock clock
    ) {
        this.rulesVersions = rulesVersions;
        this.jobs = jobs;
        this.trips = trips;
        this.audit = audit;
        this.clock = clock;
    }

    public RequestRecomputeOutput execute(RequestRecomputeInput input) {
        if (rulesVersions.findById(input.rulesVersionId()).isEmpty()) {
            throw new RulesVersionNotFoundException();
        }

        List<UUID> tripIds = resolveTripIds(input.tripIds());
        if (tripIds.isEmpty()) {
            throw new InvalidRulesVersionException("Aucun trajet à recalculer");
        }

        RecomputeJob job = jobs.save(new RecomputeJob(
                UUID.randomUUID(),
                input.rulesVersionId(),
                RecomputeJobStatus.EN_ATTENTE,
                tripIds,
                tripIds.size(),
                0,
                0,
                0,
                input.authorId(),
                clock.instant(),
                null,
                null,
                null
        ));
        audit.record("RECOMPUTE_REQUESTED", job.id(), input.authorId(), Map.of(
                "rulesVersionId", input.rulesVersionId().toString(),
                "totalTrips", tripIds.size()
        ));
        return new RequestRecomputeOutput(job);
    }

    private List<UUID> resolveTripIds(List<UUID> requested) {
        if (!requested.isEmpty()) {
            return List.copyOf(new LinkedHashSet<>(requested));
        }
        return trips.endedTripIds();
    }
}
