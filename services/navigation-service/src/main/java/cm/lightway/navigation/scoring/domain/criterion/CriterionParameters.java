package cm.lightway.navigation.scoring.domain.criterion;

import java.util.Map;

public record CriterionParameters(
        boolean active,
        double weight,
        Map<String, Object> values
) {
}
