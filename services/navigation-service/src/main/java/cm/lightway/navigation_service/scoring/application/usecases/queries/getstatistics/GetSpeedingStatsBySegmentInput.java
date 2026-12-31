package cm.lightway.navigation_service.scoring.application.usecases.queries.getstatistics;

import java.time.Instant;

public record GetSpeedingStatsBySegmentInput(
        Instant from,
        Instant to,
        int limit
) {
}
