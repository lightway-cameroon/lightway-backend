package cm.lightway.navigation_service.scoring.domain.repositories;

import cm.lightway.navigation_service.scoring.domain.entities.RecomputeJob;

import java.util.Optional;
import java.util.UUID;

public interface RecomputeJobRepository {

    RecomputeJob save(RecomputeJob job);

    Optional<RecomputeJob> findById(UUID id);
}
