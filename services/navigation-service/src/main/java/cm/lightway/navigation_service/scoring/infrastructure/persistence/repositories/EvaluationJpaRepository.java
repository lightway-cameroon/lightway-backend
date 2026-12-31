package cm.lightway.navigation_service.scoring.infrastructure.persistence.repositories;

import cm.lightway.navigation_service.scoring.infrastructure.persistence.entities.EvaluationModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface EvaluationJpaRepository extends JpaRepository<EvaluationModel, UUID> {
    Optional<EvaluationModel> findByTripIdAndRulesVersionId(UUID tripId, UUID rulesVersionId);
}
