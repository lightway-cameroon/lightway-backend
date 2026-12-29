package cm.lightway.navigation_service.scoring.domain.criterion;

import java.time.Instant;
import java.util.Map;

public record DrivingFact(
        String type,
        Instant startedAt,
        Instant endedAt,
        int startSeq,
        int endSeq,
        double latitude,
        double longitude,
        double magnitude,
        Map<String, Object> details
) {
    public DrivingFact {
        details = details == null ? Map.of() : Map.copyOf(details);
    }
}
