package cm.lightway.navigation_service.scoring.infrastructure.services;

import cm.lightway.navigation_service.scoring.application.ScoreEngine;
import cm.lightway.navigation_service.scoring.domain.entities.Evaluation;
import cm.lightway.navigation_service.scoring.domain.entities.RecomputeJob;
import cm.lightway.navigation_service.scoring.domain.enums.EvaluationStatus;
import cm.lightway.navigation_service.scoring.domain.repositories.RecomputeJobRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.util.UUID;

@Component
public class RecomputeJobProcessor {

    private static final Logger log = LoggerFactory.getLogger(RecomputeJobProcessor.class);

    private final RecomputeJobRepository jobs;
    private final ScoreEngine scoreEngine;
    private final Clock clock;

    public RecomputeJobProcessor(RecomputeJobRepository jobs, ScoreEngine scoreEngine, Clock clock) {
        this.jobs = jobs;
        this.scoreEngine = scoreEngine;
        this.clock = clock;
    }

    @Async
    public void processAsync(UUID jobId) {
        process(jobId);
    }

    public void process(UUID jobId) {
        RecomputeJob job = jobs.findById(jobId).orElse(null);
        if (job == null) {
            return;
        }
        job = jobs.save(job.start(clock.instant()));
        int processed = 0;
        int succeeded = 0;
        int failed = 0;
        try {
            for (UUID tripId : job.tripIds()) {
                try {
                    Evaluation evaluation = scoreEngine.recompute(tripId, job.rulesVersionId());
                    if (evaluation.status() == EvaluationStatus.ECHEC) {
                        failed++;
                    } else {
                        succeeded++;
                    }
                } catch (RuntimeException exception) {
                    failed++;
                    log.warn("Échec du recalcul du trajet {} pour le lot {}", tripId, jobId, exception);
                }
                processed++;
                if (processed % 10 == 0 || processed == job.totalTrips()) {
                    job = jobs.save(job.progress(processed, succeeded, failed));
                }
            }
            jobs.save(job.progress(processed, succeeded, failed).complete(clock.instant()));
        } catch (RuntimeException exception) {
            jobs.save(job.progress(processed, succeeded, failed)
                    .fail(clock.instant(), exception.getMessage()));
            throw exception;
        }
    }
}
