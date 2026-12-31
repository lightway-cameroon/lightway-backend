package cm.lightway.navigation_service.scoring.application.usecases.queries.getrecomputejob;

import cm.lightway.navigation_service.scoring.domain.exception.RecomputeJobNotFoundException;
import cm.lightway.navigation_service.scoring.domain.repositories.RecomputeJobRepository;

public final class GetRecomputeJob {

    private final RecomputeJobRepository jobs;

    public GetRecomputeJob(RecomputeJobRepository jobs) {
        this.jobs = jobs;
    }

    public GetRecomputeJobOutput execute(GetRecomputeJobInput input) {
        return jobs.findById(input.jobId())
                .map(GetRecomputeJobOutput::new)
                .orElseThrow(RecomputeJobNotFoundException::new);
    }
}
