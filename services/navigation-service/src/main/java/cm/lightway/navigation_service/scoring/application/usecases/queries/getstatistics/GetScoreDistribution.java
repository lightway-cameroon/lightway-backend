package cm.lightway.navigation_service.scoring.application.usecases.queries.getstatistics;

import cm.lightway.navigation_service.scoring.domain.repositories.StatisticsRepository;

/**
 * Use case : obtenir la distribution des scores sur une période donnée.
 */
public class GetScoreDistribution {

    private final StatisticsRepository statistics;

    public GetScoreDistribution(StatisticsRepository statistics) {
        this.statistics = statistics;
    }

    public GetScoreDistributionOutput execute(GetScoreDistributionInput input) {
        var distribution = statistics.getScoreDistribution(
                input.from(),
                input.to(),
                input.rulesVersionId()
        );
        return new GetScoreDistributionOutput(distribution);
    }
}
