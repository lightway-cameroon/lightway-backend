package cm.lightway.navigation.scoring.domain.engine;

import cm.lightway.navigation.scoring.domain.criterion.CriterionResult;

import java.util.List;
import java.util.UUID;

public record EvaluationResult(
        UUID tripId,
        UUID rulesVersionId,
        EvaluationStatus status,
        Double score,
        Double coverage,
        String reason,
        List<CriterionResult> criterionResults
) {
}
