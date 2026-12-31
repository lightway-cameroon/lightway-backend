package cm.lightway.navigation_service.scoring.infrastructure.api.responses;

import cm.lightway.navigation_service.scoring.domain.entities.RecomputeJob;
import cm.lightway.navigation_service.scoring.domain.enums.RecomputeJobStatus;

import java.time.Instant;
import java.util.UUID;

public record RecomputeJobResponse(
        UUID id,
        UUID rulesVersionId,
        RecomputeJobStatus status,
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
    public static RecomputeJobResponse from(RecomputeJob job) {
        return new RecomputeJobResponse(
                job.id(),
                job.rulesVersionId(),
                job.status(),
                job.totalTrips(),
                job.processedTrips(),
                job.succeededTrips(),
                job.failedTrips(),
                job.requestedBy(),
                job.requestedAt(),
                job.startedAt(),
                job.completedAt(),
                job.failureReason()
        );
    }
}
