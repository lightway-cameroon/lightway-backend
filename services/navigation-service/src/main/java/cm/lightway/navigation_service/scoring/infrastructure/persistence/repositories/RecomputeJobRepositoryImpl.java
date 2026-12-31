package cm.lightway.navigation_service.scoring.infrastructure.persistence.repositories;

import cm.lightway.navigation_service.scoring.domain.entities.RecomputeJob;
import cm.lightway.navigation_service.scoring.domain.repositories.RecomputeJobRepository;
import cm.lightway.navigation_service.scoring.infrastructure.persistence.entities.RecomputeJobModel;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

@Repository
public class RecomputeJobRepositoryImpl implements RecomputeJobRepository {

    private final RecomputeJobJpaRepository jobs;

    public RecomputeJobRepositoryImpl(RecomputeJobJpaRepository jobs) {
        this.jobs = jobs;
    }

    @Override
    public RecomputeJob save(RecomputeJob job) {
        RecomputeJobModel model = new RecomputeJobModel();
        model.setId(job.id());
        model.setRulesVersionId(job.rulesVersionId());
        model.setStatus(job.status());
        model.setTripIds(new ArrayList<>(job.tripIds()));
        model.setTotalTrips(job.totalTrips());
        model.setProcessedTrips(job.processedTrips());
        model.setSucceededTrips(job.succeededTrips());
        model.setFailedTrips(job.failedTrips());
        model.setRequestedBy(job.requestedBy());
        model.setRequestedAt(job.requestedAt());
        model.setStartedAt(job.startedAt());
        model.setCompletedAt(job.completedAt());
        model.setFailureReason(job.failureReason());
        return toDomain(jobs.save(model));
    }

    @Override
    public Optional<RecomputeJob> findById(UUID id) {
        return jobs.findById(id).map(this::toDomain);
    }

    private RecomputeJob toDomain(RecomputeJobModel model) {
        return new RecomputeJob(
                model.getId(),
                model.getRulesVersionId(),
                model.getStatus(),
                model.getTripIds(),
                model.getTotalTrips(),
                model.getProcessedTrips(),
                model.getSucceededTrips(),
                model.getFailedTrips(),
                model.getRequestedBy(),
                model.getRequestedAt(),
                model.getStartedAt(),
                model.getCompletedAt(),
                model.getFailureReason()
        );
    }
}
