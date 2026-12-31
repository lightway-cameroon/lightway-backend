package cm.lightway.navigation_service.scoring.application.usecases.queries.getstatistics;

import cm.lightway.navigation_service.scoring.domain.repositories.StatisticsRepository;

/**
 * Use case : obtenir les statistiques d'excès de vitesse par tronçon.
 */
public class GetSpeedingStatsBySegment {

    private final StatisticsRepository statistics;

    public GetSpeedingStatsBySegment(StatisticsRepository statistics) {
        this.statistics = statistics;
    }

    public GetSpeedingStatsBySegmentOutput execute(GetSpeedingStatsBySegmentInput input) {
        var segments = statistics.getSpeedingStatsBySegment(
                input.from(),
                input.to(),
                input.limit()
        );
        return new GetSpeedingStatsBySegmentOutput(segments);
    }
}
