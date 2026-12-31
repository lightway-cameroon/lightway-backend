package cm.lightway.navigation_service.scoring.application.usecases.queries.getstatistics;

import java.time.Instant;

public record GetSpeedingStatsByTimeSlotInput(
        Instant from,
        Instant to
) {
}
