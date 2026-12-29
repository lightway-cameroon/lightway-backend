package cm.lightway.navigation_service.scoring.domain.repositories;

import cm.lightway.navigation_service.scoring.domain.entities.Evaluation;

import java.util.Optional;
import java.util.UUID;

public interface EvaluationRepository {

    Evaluation save(Evaluation evaluation);

    Optional<Evaluation> findByTripIdAndRulesVersionId(UUID tripId, UUID rulesVersionId);
}
