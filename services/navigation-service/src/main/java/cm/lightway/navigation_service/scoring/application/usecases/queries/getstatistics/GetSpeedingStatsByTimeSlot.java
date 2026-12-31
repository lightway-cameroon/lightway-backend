package cm.lightway.navigation_service.scoring.application.usecases.queries.getstatistics;

import cm.lightway.navigation_service.scoring.domain.repositories.StatisticsRepository;

/**
 * Use case : obtenir les statistiques d'excès de vitesse par tranche horaire.
 */
public class GetSpeedingStatsByTimeSlot {

    private final StatisticsRepository statistics;

    public GetSpeedingStatsByTimeSlot(StatisticsRepository statistics) {
        this.statistics = statistics;
    }

    public GetSpeedingStatsByTimeSlotOutput execute(GetSpeedingStatsByTimeSlotInput input) {
        var timeSlots = statistics.getSpeedingStatsByTimeSlot(
                input.from(),
                input.to()
        );
        return new GetSpeedingStatsByTimeSlotOutput(timeSlots);
    }
}
