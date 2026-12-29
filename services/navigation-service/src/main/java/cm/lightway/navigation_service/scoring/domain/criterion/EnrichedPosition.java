package cm.lightway.navigation_service.scoring.domain.criterion;

import cm.lightway.navigation_service.shared.domain.enums.LimitSource;
import cm.lightway.navigation_service.shared.domain.enums.Reliability;

import java.time.Instant;
import java.util.Map;

public record EnrichedPosition(
        int seq,
        Instant recordedAt,
        double latitude,
        double longitude,
        Double speedKmh,
        Double accuracyM,
        Double headingDeg,
        Map<String, Double> extras,
        Integer limitKmh,
        LimitSource source,
        Reliability reliability
) {
    public EnrichedPosition {
        extras = extras == null ? Map.of() : Map.copyOf(extras);
    }
}
