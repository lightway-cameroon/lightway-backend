package cm.lightway.navigation_service.scoring.infrastructure.persistence.repositories;

import cm.lightway.navigation_service.scoring.domain.entities.RuleCriterion;
import cm.lightway.navigation_service.scoring.domain.entities.RulesVersion;
import cm.lightway.navigation_service.scoring.domain.enums.RulesVersionStatus;
import cm.lightway.navigation_service.scoring.domain.repositories.RulesVersionRepository;
import cm.lightway.navigation_service.scoring.infrastructure.persistence.entities.RuleCriterionModel;
import cm.lightway.navigation_service.scoring.infrastructure.persistence.entities.RulesVersionModel;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class RulesVersionRepositoryImpl implements RulesVersionRepository {

    private final RulesVersionJpaRepository versions;
    private final RuleCriterionJpaRepository criteria;

    public RulesVersionRepositoryImpl(RulesVersionJpaRepository versions, RuleCriterionJpaRepository criteria) {
        this.versions = versions;
        this.criteria = criteria;
    }

    @Override
    public RulesVersion save(RulesVersion version) {
        RulesVersionModel model = new RulesVersionModel();
        model.setId(version.id());
        model.setVersionNumber(version.versionNumber());
        model.setStatus(version.status());
        model.setCreatedAt(version.createdAt());
        model.setActivatedAt(version.activatedAt());
        versions.save(model);
        criteria.deleteByRulesVersionId(version.id());
        for (RuleCriterion criterion : version.criteria()) {
            RuleCriterionModel criterionModel = new RuleCriterionModel();
            criterionModel.setId(UUID.randomUUID());
            criterionModel.setRulesVersionId(version.id());
            criterionModel.setCriterionCode(criterion.criterionCode());
            criterionModel.setEnabled(criterion.enabled());
            criterionModel.setWeight(criterion.weight());
            criterionModel.setParameters(criterion.parameters());
            criteria.save(criterionModel);
        }
        return toDomain(model);
    }

    @Override
    public Optional<RulesVersion> findById(UUID id) {
        return versions.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<RulesVersion> findActive() {
        return versions.findFirstByStatus(RulesVersionStatus.ACTIVE).map(this::toDomain);
    }

    @Override
    public List<RulesVersion> findAllOrderedByVersionNumberDesc() {
        return versions.findAllByOrderByVersionNumberDesc().stream().map(this::toDomain).toList();
    }

    @Override
    public int nextVersionNumber() {
        return versions.findMaxVersionNumber() + 1;
    }

    @Override
    public boolean existsAny() {
        return versions.count() > 0;
    }

    private RulesVersion toDomain(RulesVersionModel model) {
        List<RuleCriterion> ruleCriteria = criteria.findByRulesVersionId(model.getId()).stream()
                .map(criterion -> new RuleCriterion(
                        criterion.getCriterionCode(),
                        criterion.isEnabled(),
                        criterion.getWeight(),
                        criterion.getParameters()))
                .toList();
        return new RulesVersion(
                model.getId(),
                model.getVersionNumber(),
                model.getStatus(),
                model.getCreatedAt(),
                model.getActivatedAt(),
                ruleCriteria);
    }
}
