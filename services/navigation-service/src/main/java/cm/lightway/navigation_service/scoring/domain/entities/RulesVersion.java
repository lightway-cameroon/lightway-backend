package cm.lightway.navigation_service.scoring.domain.entities;

import cm.lightway.navigation_service.scoring.domain.enums.RulesVersionStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record RulesVersion(
        UUID id,
        int versionNumber,
        RulesVersionStatus status,
        Instant createdAt,
        Instant activatedAt,
        List<RuleCriterion> criteria
) {
    public RulesVersion {
        criteria = criteria == null ? List.of() : List.copyOf(criteria);
    }
}
