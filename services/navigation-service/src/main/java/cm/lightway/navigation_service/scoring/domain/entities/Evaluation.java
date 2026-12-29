package cm.lightway.navigation_service.scoring.domain.entities;

import cm.lightway.navigation_service.scoring.domain.enums.EvaluationStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record Evaluation(
        UUID id,
        UUID tripId,
        UUID rulesVersionId,
        EvaluationStatus status,
        Double globalScore,
        double coverage,
        int attempts,
        String reason,
        Instant evaluatedAt,
        List<CriterionScore> criterionScores
) {
    public Evaluation {
        criterionScores = criterionScores == null ? List.of() : List.copyOf(criterionScores);
    }
}
