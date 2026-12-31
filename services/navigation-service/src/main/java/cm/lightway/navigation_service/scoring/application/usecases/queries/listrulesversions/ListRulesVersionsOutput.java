package cm.lightway.navigation_service.scoring.application.usecases.queries.listrulesversions;

import cm.lightway.navigation_service.scoring.domain.entities.RulesVersion;

import java.util.List;

public record ListRulesVersionsOutput(List<RulesVersion> versions) {
    public ListRulesVersionsOutput {
        versions = versions == null ? List.of() : List.copyOf(versions);
    }
}
