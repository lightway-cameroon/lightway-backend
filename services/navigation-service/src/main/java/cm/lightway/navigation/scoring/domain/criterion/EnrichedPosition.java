package cm.lightway.navigation.scoring.domain.criterion;

import java.time.Instant;
import java.util.Map;

public record EnrichedPosition(
        int seq,
        Instant recordedAt,
        double latitude,
        double longitude,
        double speedKmh,
        double accuracyM,
        Double headingDeg,
        Map<String, Double> extras,
        Double limitKmh,
        LimitSource source,
        LimitReliability reliability
) {
}
