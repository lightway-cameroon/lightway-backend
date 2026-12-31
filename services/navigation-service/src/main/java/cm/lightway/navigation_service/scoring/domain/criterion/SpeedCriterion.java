package cm.lightway.navigation_service.scoring.domain.criterion;

import cm.lightway.navigation_service.shared.domain.enums.Reliability;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Critère vitesse v1 : un excès n'est retenu qu'après la durée minimale,
 * et seulement sur une limite assez fiable.
 */
public final class SpeedCriterion implements DrivingCriterion {

    public static final String CODE = "SPEED";

    @Override
    public String code() {
        return CODE;
    }

    @Override
    public CriterionResult evaluate(
            TripContext trip,
            List<EnrichedPosition> positions,
            CriterionParameters parameters
    ) {
        double toleranceKmh = parameters.number("toleranceKmh", 5);
        double minimumDurationSeconds = parameters.number("minimumDurationSeconds", 5);
        double maximumAccuracyM = parameters.number("maximumAccuracyM", 30);
        double minimumSpeedKmh = parameters.number("minimumSpeedKmh", 5);
        Reliability minimumReliability = Reliability.valueOf(
                parameters.text("minimumReliability", Reliability.MOYENNE.name()));
        double minimumCoverage = parameters.number("minimumCoverage", 0.50);

        List<EnrichedPosition> usable = positions.stream()
                .filter(position -> position.accuracyM() == null || position.accuracyM() <= maximumAccuracyM)
                .filter(position -> position.speedKmh() != null && position.speedKmh() >= minimumSpeedKmh)
                .toList();

        if (usable.size() < 2) {
            return CriterionResult.skipped(CODE, 0);
        }

        double evaluatedSeconds = 0;
        double reliableSeconds = 0;
        double retainedSpeedingSeconds = 0;
        double maxExcessKmh = 0;
        List<DrivingFact> facts = new ArrayList<>();

        SpeedingWindow window = null;
        for (int i = 1; i < usable.size(); i++) {
            EnrichedPosition previous = usable.get(i - 1);
            EnrichedPosition current = usable.get(i);
            double segmentSeconds = Math.max(0, Duration.between(previous.recordedAt(), current.recordedAt()).toMillis() / 1000.0);
            evaluatedSeconds += segmentSeconds;

            boolean reliable = isReliable(current, minimumReliability);
            if (reliable) {
                reliableSeconds += segmentSeconds;
            }

            boolean speeding = reliable
                    && current.limitKmh() != null
                    && current.speedKmh() > current.limitKmh() + toleranceKmh;
            if (speeding) {
                double excess = current.speedKmh() - current.limitKmh();
                if (window == null) {
                    window = new SpeedingWindow(current, current, excess);
                } else {
                    window = window.extend(current, excess);
                }
            } else if (window != null) {
                double retained = closeWindow(window, minimumDurationSeconds, facts);
                retainedSpeedingSeconds += retained;
                if (retained > 0) {
                    maxExcessKmh = Math.max(maxExcessKmh, window.maxExcessKmh);
                }
                window = null;
            }
        }
        if (window != null) {
            double retained = closeWindow(window, minimumDurationSeconds, facts);
            retainedSpeedingSeconds += retained;
            if (retained > 0) {
                maxExcessKmh = Math.max(maxExcessKmh, window.maxExcessKmh);
            }
        }

        double coverage = evaluatedSeconds == 0 ? 0 : reliableSeconds / evaluatedSeconds;
        if (coverage < minimumCoverage) {
            return CriterionResult.skipped(CODE, coverage);
        }

        double p1 = evaluatedSeconds == 0 ? 0 : retainedSpeedingSeconds / evaluatedSeconds;
        double p2 = Math.min(1, maxExcessKmh / 30.0);
        double subScore = clamp(100 * (1 - (0.6 * p1 + 0.4 * p2)));

        Map<String, Double> measures = new LinkedHashMap<>();
        measures.put("speedingCount", (double) facts.size());
        measures.put("p1", p1);
        measures.put("maxExcessKmh", maxExcessKmh);
        measures.put("coverage", coverage);
        return new CriterionResult(CODE, subScore, true, coverage, measures, facts);
    }

    private static boolean isReliable(EnrichedPosition position, Reliability minimum) {
        if (position.reliability() == null || position.limitKmh() == null) {
            return false;
        }
        return rank(position.reliability()) <= rank(minimum);
    }

    private static int rank(Reliability reliability) {
        return switch (reliability) {
            case ELEVEE -> 0;
            case MOYENNE -> 1;
            case FAIBLE -> 2;
            case AUCUNE -> 3;
        };
    }

    private static double closeWindow(SpeedingWindow window, double minimumDurationSeconds, List<DrivingFact> facts) {
        double duration = window.durationSeconds();
        if (duration < minimumDurationSeconds) {
            return 0;
        }
        facts.add(new DrivingFact(
                "SPEEDING",
                window.start.recordedAt(),
                window.end.recordedAt(),
                window.start.seq(),
                window.end.seq(),
                window.end.latitude(),
                window.end.longitude(),
                window.maxExcessKmh,
                Map.of("durationSeconds", duration)
        ));
        return duration;
    }

    private static double clamp(double value) {
        return Math.max(0, Math.min(100, value));
    }

    private record SpeedingWindow(EnrichedPosition start, EnrichedPosition end, double maxExcessKmh) {
        SpeedingWindow extend(EnrichedPosition next, double excess) {
            return new SpeedingWindow(start, next, Math.max(maxExcessKmh, excess));
        }

        double durationSeconds() {
            return Math.max(0, Duration.between(start.recordedAt(), end.recordedAt()).toMillis() / 1000.0);
        }
    }
}
