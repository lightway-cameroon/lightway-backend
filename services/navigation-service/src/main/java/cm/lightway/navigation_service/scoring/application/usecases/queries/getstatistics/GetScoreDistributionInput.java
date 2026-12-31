package cm.lightway.navigation_service.scoring.application.usecases.queries.getstatistics;

import java.time.Instant;
import java.util.UUID;

public record GetScoreDistributionInput(
        Instant from,
        Instant to,
        UUID rulesVersionId
) {
}
