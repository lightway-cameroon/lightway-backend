package cm.lightway.navigation.scoring.domain.criterion;

import java.util.List;
import java.util.Map;

public record CriterionResult(
        String criterionCode,
        double subScore,
        boolean evaluated,
        Map<String, Double> measures,
        List<DrivingFact> facts
) {
}
