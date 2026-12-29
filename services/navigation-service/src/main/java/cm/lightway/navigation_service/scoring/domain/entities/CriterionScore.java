package cm.lightway.navigation_service.scoring.domain.entities;

import cm.lightway.navigation_service.scoring.domain.criterion.DrivingFact;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public record CriterionScore(
        UUID id,
        String criterionCode,
        double subScore,
        boolean evaluated,
        double coverage,
        Map<String, Double> measures,
        List<DrivingFact> facts
) {
    public CriterionScore {
        measures = measures == null ? Map.of() : Map.copyOf(measures);
        facts = facts == null ? List.of() : List.copyOf(facts);
    }
}
