package cm.lightway.navigation_service.scoring.domain.criterion;

import cm.lightway.navigation_service.shared.domain.enums.LimitSource;
import cm.lightway.navigation_service.shared.domain.enums.Reliability;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpeedCriterionTest {

    private final SpeedCriterion criterion = new SpeedCriterion();
    private final CriterionParameters parameters = new CriterionParameters(Map.of());
    private final TripContext trip = new TripContext(
            UUID.randomUUID(),
            Instant.parse("2026-12-28T08:00:00Z"),
            Instant.parse("2026-12-28T08:02:29Z"));

    @Test
    void scoresOneHundredWhenNoSpeeding() {
        CriterionResult result = criterion.evaluate(trip, tripAtSpeed(45, 8, 50, Reliability.MOYENNE), parameters);

        assertTrue(result.evaluated());
        assertEquals(100, result.subScore());
        assertEquals(0, result.facts().size());
    }

    @Test
    void ignoresBriefSpeedingUnderFiveSeconds() {
        List<EnrichedPosition> positions = tripAtSpeed(45, 8, 50, Reliability.MOYENNE);
        positions.set(49, speeding(positions.get(49), 68));
        positions.set(50, speeding(positions.get(50), 68));
        positions.set(51, speeding(positions.get(51), 68));

        CriterionResult result = criterion.evaluate(trip, positions, parameters);

        assertTrue(result.evaluated());
        assertEquals(0, result.facts().size());
        assertEquals(100, result.subScore());
    }

    @Test
    void retainsProlongedSpeeding() {
        List<EnrichedPosition> positions = tripAtSpeed(45, 8, 50, Reliability.MOYENNE);
        for (int i = 49; i < 64; i++) {
            positions.set(i, speeding(positions.get(i), 68));
        }

        CriterionResult result = criterion.evaluate(trip, positions, parameters);

        assertTrue(result.evaluated());
        assertEquals(1, result.facts().size());
        assertTrue(result.subScore() < 100);
    }

    @Test
    void skipsWhenReliableCoverageIsTooLow() {
        CriterionResult result = criterion.evaluate(trip, tripAtSpeed(45, 8, null, Reliability.AUCUNE), parameters);

        assertFalse(result.evaluated());
    }

    @Test
    void skipsWhenGpsIsTooImprecise() {
        CriterionResult result = criterion.evaluate(trip, tripAtSpeed(45, 45, 50, Reliability.MOYENNE), parameters);

        assertFalse(result.evaluated());
    }

    private static List<EnrichedPosition> tripAtSpeed(
            double speedKmh,
            double accuracyM,
            Integer limitKmh,
            Reliability reliability
    ) {
        Instant start = Instant.parse("2026-12-28T08:00:00Z");
        List<EnrichedPosition> positions = new ArrayList<>();
        for (int seq = 1; seq <= 150; seq++) {
            positions.add(new EnrichedPosition(
                    seq,
                    start.plusSeconds(seq - 1),
                    3.848,
                    11.5021 + (seq - 1) * 0.0001,
                    speedKmh,
                    accuracyM,
                    90.0,
                    Map.of(),
                    limitKmh,
                    limitKmh == null ? LimitSource.INCONNUE : LimitSource.OSM,
                    reliability
            ));
        }
        return positions;
    }

    private static EnrichedPosition speeding(EnrichedPosition position, double speedKmh) {
        return new EnrichedPosition(
                position.seq(),
                position.recordedAt(),
                position.latitude(),
                position.longitude(),
                speedKmh,
                position.accuracyM(),
                position.headingDeg(),
                position.extras(),
                position.limitKmh(),
                position.source(),
                position.reliability()
        );
    }
}
