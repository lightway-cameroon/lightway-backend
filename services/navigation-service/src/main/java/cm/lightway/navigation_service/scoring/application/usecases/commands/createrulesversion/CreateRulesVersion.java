package cm.lightway.navigation_service.scoring.application.usecases.commands.createrulesversion;

import cm.lightway.navigation_service.scoring.domain.criterion.DrivingCriterion;
import cm.lightway.navigation_service.scoring.domain.entities.RuleCriterion;
import cm.lightway.navigation_service.scoring.domain.entities.RulesVersion;
import cm.lightway.navigation_service.scoring.domain.enums.RulesVersionStatus;
import cm.lightway.navigation_service.scoring.domain.exception.InvalidRulesVersionException;
import cm.lightway.navigation_service.scoring.domain.repositories.RulesVersionAudit;
import cm.lightway.navigation_service.scoring.domain.repositories.RulesVersionRepository;

import java.time.Clock;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public final class CreateRulesVersion {

    private final RulesVersionRepository rulesVersions;
    private final RulesVersionAudit audit;
    private final Set<String> knownCriteria;
    private final Clock clock;

    public CreateRulesVersion(
            RulesVersionRepository rulesVersions,
            RulesVersionAudit audit,
            List<DrivingCriterion> criteria,
            Clock clock
    ) {
        this.rulesVersions = rulesVersions;
        this.audit = audit;
        this.knownCriteria = criteria.stream().map(DrivingCriterion::code).collect(Collectors.toUnmodifiableSet());
        this.clock = clock;
    }

    public CreateRulesVersionOutput execute(CreateRulesVersionInput input) {
        validate(input.criteria());
        RulesVersion version = rulesVersions.save(new RulesVersion(
                UUID.randomUUID(),
                rulesVersions.nextVersionNumber(),
                RulesVersionStatus.BROUILLON,
                clock.instant(),
                null,
                input.criteria()
        ));
        audit.record("RULES_VERSION_CREATED", version.id(), input.authorId(), Map.of(
                "versionNumber", version.versionNumber(),
                "criteriaCount", version.criteria().size()
        ));
        return new CreateRulesVersionOutput(version);
    }

    private void validate(List<RuleCriterion> criteria) {
        if (criteria.isEmpty()) {
            throw new InvalidRulesVersionException("Au moins un critère est requis");
        }
        Set<String> seen = new HashSet<>();
        for (RuleCriterion criterion : criteria) {
            if (criterion.criterionCode() == null || criterion.criterionCode().isBlank()) {
                throw new InvalidRulesVersionException("Le code du critère est requis");
            }
            if (!knownCriteria.contains(criterion.criterionCode())) {
                throw new InvalidRulesVersionException(
                        "Critère inconnu : " + criterion.criterionCode());
            }
            if (!seen.add(criterion.criterionCode())) {
                throw new InvalidRulesVersionException(
                        "Critère en double : " + criterion.criterionCode());
            }
            if (criterion.weight() <= 0) {
                throw new InvalidRulesVersionException(
                        "Le poids doit être strictement positif pour " + criterion.criterionCode());
            }
        }
    }
}
