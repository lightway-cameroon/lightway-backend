package cm.lightway.navigation.scoring.domain.criterion;

import java.time.Instant;
import java.util.Map;

public record DrivingFact(
        String type,
        Instant startedAt,
        Instant endedAt,
        double latitude,
        double longitude,
        double magnitude,
        Map<String, Object> details
) {
}
