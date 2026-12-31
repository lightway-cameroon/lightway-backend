package cm.lightway.navigation_service.scoring.application.usecases.queries.getstatistics;

import cm.lightway.navigation_service.scoring.domain.entities.ScoreDistribution;

public record GetScoreDistributionOutput(
        ScoreDistribution distribution
) {
}
