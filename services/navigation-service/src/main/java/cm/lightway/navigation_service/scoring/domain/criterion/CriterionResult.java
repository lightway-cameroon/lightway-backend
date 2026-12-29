package cm.lightway.navigation_service.scoring.domain.criterion;

import java.util.List;
import java.util.Map;

public record CriterionResult(
        String criterionCode,
        double subScore,
        boolean evaluated,
        double coverage,
        Map<String, Double> measures,
        List<DrivingFact> facts
) {
    public CriterionResult {
        measures = measures == null ? Map.of() : Map.copyOf(measures);
        facts = facts == null ? List.of() : List.copyOf(facts);
    }

    public static CriterionResult skipped(String criterionCode, double coverage) {
        return new CriterionResult(criterionCode, 0, false, coverage, Map.of("coverage", coverage), List.of());
    }
}
