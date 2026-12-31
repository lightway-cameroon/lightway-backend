package cm.lightway.navigation_service.scoring.domain.entities;

import cm.lightway.navigation_service.scoring.domain.enums.RecomputeJobStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record RecomputeJob(
        UUID id,
        UUID rulesVersionId,
        RecomputeJobStatus status,
        List<UUID> tripIds,
        int totalTrips,
        int processedTrips,
        int succeededTrips,
        int failedTrips,
        UUID requestedBy,
        Instant requestedAt,
        Instant startedAt,
        Instant completedAt,
        String failureReason
) {
    public RecomputeJob {
        tripIds = tripIds == null ? List.of() : List.copyOf(tripIds);
    }

    public RecomputeJob start(Instant at) {
        return new RecomputeJob(
                id, rulesVersionId, RecomputeJobStatus.EN_COURS, tripIds, totalTrips,
                processedTrips, succeededTrips, failedTrips, requestedBy, requestedAt,
                at, completedAt, failureReason);
    }

    public RecomputeJob progress(int processed, int succeeded, int failed) {
        return new RecomputeJob(
                id, rulesVersionId, status, tripIds, totalTrips,
                processed, succeeded, failed, requestedBy, requestedAt,
                startedAt, completedAt, failureReason);
    }

    public RecomputeJob complete(Instant at) {
        return new RecomputeJob(
                id, rulesVersionId, RecomputeJobStatus.TERMINE, tripIds, totalTrips,
                processedTrips, succeededTrips, failedTrips, requestedBy, requestedAt,
                startedAt, at, failureReason);
    }

    public RecomputeJob fail(Instant at, String reason) {
        return new RecomputeJob(
                id, rulesVersionId, RecomputeJobStatus.ECHEC, tripIds, totalTrips,
                processedTrips, succeededTrips, failedTrips, requestedBy, requestedAt,
                startedAt, at, reason);
    }
}
