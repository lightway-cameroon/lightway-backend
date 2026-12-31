package cm.lightway.navigation_service.scoring.domain.entities;

import java.util.Map;

public record RuleCriterion(
        String criterionCode,
        boolean enabled,
        double weight,
        Map<String, Object> parameters
) {
    public RuleCriterion {
        parameters = parameters == null ? Map.of() : Map.copyOf(parameters);
    }
}
