package cm.lightway.navigation_service.scoring.infrastructure.persistence.repositories;

import cm.lightway.navigation_service.scoring.infrastructure.persistence.entities.RuleCriterionModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RuleCriterionJpaRepository extends JpaRepository<RuleCriterionModel, UUID> {
    List<RuleCriterionModel> findByRulesVersionId(UUID rulesVersionId);

    void deleteByRulesVersionId(UUID rulesVersionId);
}
