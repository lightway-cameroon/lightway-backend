package cm.lightway.navigation_service.scoring.infrastructure.persistence.repositories;

import cm.lightway.navigation_service.scoring.infrastructure.persistence.entities.CriterionScoreModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CriterionScoreJpaRepository extends JpaRepository<CriterionScoreModel, UUID> {
    List<CriterionScoreModel> findByEvaluationId(UUID evaluationId);

    void deleteByEvaluationId(UUID evaluationId);
}
