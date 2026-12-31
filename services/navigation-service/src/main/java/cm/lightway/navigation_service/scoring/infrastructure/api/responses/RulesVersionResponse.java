package cm.lightway.navigation_service.scoring.infrastructure.api.responses;

import cm.lightway.navigation_service.scoring.domain.entities.RuleCriterion;
import cm.lightway.navigation_service.scoring.domain.entities.RulesVersion;
import cm.lightway.navigation_service.scoring.domain.enums.RulesVersionStatus;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record RulesVersionResponse(
        UUID id,
        int versionNumber,
        RulesVersionStatus status,
        Instant createdAt,
        Instant activatedAt,
        List<CriterionResponse> criteria
) {
    public RulesVersionResponse {
        criteria = criteria == null ? List.of() : List.copyOf(criteria);
    }

    public static RulesVersionResponse from(RulesVersion version) {
        return new RulesVersionResponse(
                version.id(),
                version.versionNumber(),
                version.status(),
                version.createdAt(),
                version.activatedAt(),
                version.criteria().stream().map(CriterionResponse::from).toList()
        );
    }

    public record CriterionResponse(
            String criterionCode,
            boolean enabled,
            double weight,
            Map<String, Object> parameters
    ) {
        public CriterionResponse {
            parameters = parameters == null ? Map.of() : Map.copyOf(parameters);
        }

        public static CriterionResponse from(RuleCriterion criterion) {
            return new CriterionResponse(
                    criterion.criterionCode(),
                    criterion.enabled(),
                    criterion.weight(),
                    criterion.parameters()
            );
        }
    }

    public record ListResponse(List<RulesVersionResponse> versions) {
        public ListResponse {
            versions = versions == null ? List.of() : List.copyOf(versions);
        }
    }
}
