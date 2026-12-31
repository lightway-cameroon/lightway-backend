package cm.lightway.navigation_service.scoring.infrastructure.api.controllers;

import cm.lightway.navigation_service.scoring.application.usecases.queries.getrecomputejob.GetRecomputeJob;
import cm.lightway.navigation_service.scoring.application.usecases.queries.getrecomputejob.GetRecomputeJobInput;
import cm.lightway.navigation_service.scoring.infrastructure.api.responses.RecomputeJobResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/admin/navigation/recompute-jobs")
public class RecomputeJobController {

    private final GetRecomputeJob getRecomputeJob;

    public RecomputeJobController(GetRecomputeJob getRecomputeJob) {
        this.getRecomputeJob = getRecomputeJob;
    }

    @GetMapping("/{id}")
    public RecomputeJobResponse get(@PathVariable UUID id) {
        return RecomputeJobResponse.from(
                getRecomputeJob.execute(new GetRecomputeJobInput(id)).job());
    }
}
