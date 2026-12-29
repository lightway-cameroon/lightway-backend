package cm.lightway.navigation_service.scoring.application.usecases.commands;

import cm.lightway.navigation_service.scoring.application.ScoreEngine;
import cm.lightway.navigation_service.scoring.domain.criterion.CriterionParameters;
import cm.lightway.navigation_service.scoring.domain.criterion.CriterionResult;
import cm.lightway.navigation_service.scoring.domain.criterion.DrivingCriterion;
import cm.lightway.navigation_service.scoring.domain.criterion.EnrichedPosition;
import cm.lightway.navigation_service.scoring.domain.criterion.TripContext;
import cm.lightway.navigation_service.scoring.domain.entities.CriterionScore;
import cm.lightway.navigation_service.scoring.domain.entities.Evaluation;
import cm.lightway.navigation_service.scoring.domain.entities.RuleCriterion;
import cm.lightway.navigation_service.scoring.domain.entities.RulesVersion;
import cm.lightway.navigation_service.scoring.domain.enums.EvaluationStatus;
import cm.lightway.navigation_service.scoring.domain.exception.RulesVersionNotFoundException;
import cm.lightway.navigation_service.scoring.domain.repositories.EvaluationRepository;
import cm.lightway.navigation_service.scoring.domain.repositories.RulesVersionRepository;
import cm.lightway.navigation_service.shared.application.SpeedLimitLookup;
import cm.lightway.navigation_service.shared.application.TripPositionsLookup;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;
import cm.lightway.navigation_service.shared.domain.enums.Coverage;
import cm.lightway.navigation_service.shared.domain.enums.Reliability;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

public class EvaluateTrip implements ScoreEngine {

    private static final int MIN_POINTS = 20;
    private static final long MIN_DURATION_SECONDS = 120;
    private static final double MIN_DISTANCE_M = 500;

    private final TripPositionsLookup trips;
    private final SpeedLimitLookup speedLimits;
    private final RulesVersionRepository rulesVersions;
    private final EvaluationRepository evaluations;
    private final Map<String, DrivingCriterion> criteria;
    private final Clock clock;

    public EvaluateTrip(
            TripPositionsLookup trips,
            SpeedLimitLookup speedLimits,
            RulesVersionRepository rulesVersions,
            EvaluationRepository evaluations,
            List<DrivingCriterion> criteria,
            Clock clock
    ) {
        this.trips = trips;
        this.speedLimits = speedLimits;
        this.rulesVersions = rulesVersions;
        this.evaluations = evaluations;
        this.criteria = criteria.stream().collect(Collectors.toMap(DrivingCriterion::code, Function.identity()));
        this.clock = clock;
    }

    @Override
    public Evaluation evaluate(UUID tripId) {
        RulesVersion active = rulesVersions.findActive().orElseThrow(RulesVersionNotFoundException::new);
        return evaluate(tripId, active, false);
    }

    @Override
    public Evaluation recompute(UUID tripId, UUID rulesVersionId) {
        RulesVersion version = rulesVersions.findById(rulesVersionId).orElseThrow(RulesVersionNotFoundException::new);
        return evaluate(tripId, version, true);
    }

    private Evaluation evaluate(UUID tripId, RulesVersion version, boolean force) {
        var existing = evaluations.findByTripIdAndRulesVersionId(tripId, version.id());
        if (existing.isPresent() && !force && existing.get().status() == EvaluationStatus.CALCULE) {
            return existing.get();
        }

        Instant now = clock.instant();
        int attempts = existing.map(Evaluation::attempts).orElse(0) + 1;
        UUID evaluationId = existing.map(Evaluation::id).orElseGet(UUID::randomUUID);

        var trip = trips.findTrip(tripId);
        if (trip.isEmpty()) {
            return save(evaluationId, tripId, version.id(), EvaluationStatus.ECHEC, null, 0, attempts,
                    "Trajet introuvable", now, List.of());
        }
        if ("ANNULE".equals(trip.get().status())) {
            return save(evaluationId, tripId, version.id(), EvaluationStatus.NON_EVALUABLE, null, 0, attempts,
                    "Un trajet annulé n'est jamais évalué", now, List.of());
        }

        List<TripPositionsLookup.TripPosition> positions = trips.positions(tripId);
        String notEvaluable = notEvaluableReason(trip.get(), positions);
        if (notEvaluable != null) {
            return save(evaluationId, tripId, version.id(), EvaluationStatus.NON_EVALUABLE, null, 0, attempts,
                    notEvaluable, now, List.of());
        }

        try {
            Enrichment enrichment = enrich(positions);
            TripContext context = new TripContext(tripId, trip.get().startedAt(), trip.get().endedAt());
            List<CriterionScore> scores = new ArrayList<>();
            double weighted = 0;
            double weights = 0;
            for (RuleCriterion rule : version.criteria()) {
                if (!rule.enabled()) {
                    continue;
                }
                DrivingCriterion criterion = criteria.get(rule.criterionCode());
                if (criterion == null) {
                    continue;
                }
                CriterionResult result = criterion.evaluate(context, enrichment.positions(),
                        new CriterionParameters(rule.parameters()));
                scores.add(new CriterionScore(UUID.randomUUID(), result.criterionCode(), result.subScore(),
                        result.evaluated(), result.coverage(), result.measures(), result.facts()));
                if (result.evaluated()) {
                    weighted += rule.weight() * result.subScore();
                    weights += rule.weight();
                }
            }

            Double global = weights == 0 ? null : weighted / weights;
            EvaluationStatus status = enrichment.partial()
                    ? EvaluationStatus.INCOMPLET
                    : (global == null ? EvaluationStatus.NON_EVALUABLE : EvaluationStatus.CALCULE);
            String reason = enrichment.partial()
                    ? "Couverture des limites partielle"
                    : (global == null ? "Aucun critère évalué" : null);
            return save(evaluationId, tripId, version.id(), status, global, enrichment.coverage(), attempts,
                    reason, now, scores);
        } catch (RuntimeException exception) {
            return save(evaluationId, tripId, version.id(), EvaluationStatus.ECHEC, null, 0, attempts,
                    exception.getMessage(), now, List.of());
        }
    }

    private Enrichment enrich(List<TripPositionsLookup.TripPosition> positions) {
        List<EnrichedPosition> enriched = new ArrayList<>();
        boolean partial = false;
        int reliable = 0;
        for (int start = 0; start < positions.size(); start += SpeedLimitLookup.MAX_BATCH) {
            List<TripPositionsLookup.TripPosition> batch = positions.subList(
                    start, Math.min(start + SpeedLimitLookup.MAX_BATCH, positions.size()));
            List<GeoPoint> points = batch.stream()
                    .map(position -> new GeoPoint(position.latitude(), position.longitude(), position.headingDeg()))
                    .toList();
            SpeedLimitLookup.Result result = speedLimits.lookup(points);
            if (result.coverage() == Coverage.PARTIELLE) {
                partial = true;
            }
            for (int i = 0; i < batch.size(); i++) {
                TripPositionsLookup.TripPosition position = batch.get(i);
                SpeedLimitLookup.Limit limit = result.limits().get(i);
                if (limit.limitKmh() != null && isReliable(limit.reliability())) {
                    reliable++;
                }
                enriched.add(new EnrichedPosition(
                        position.seq(),
                        position.recordedAt(),
                        position.latitude(),
                        position.longitude(),
                        position.speedKmh(),
                        position.accuracyM(),
                        position.headingDeg(),
                        position.extras(),
                        limit.limitKmh(),
                        limit.source(),
                        limit.reliability()
                ));
            }
        }
        double coverage = positions.isEmpty() ? 0 : (double) reliable / positions.size();
        return new Enrichment(List.copyOf(enriched), partial, coverage);
    }

    private String notEvaluableReason(
            TripPositionsLookup.TripSnapshot trip,
            List<TripPositionsLookup.TripPosition> positions
    ) {
        if (positions.size() < MIN_POINTS) {
            return "Moins de 20 positions";
        }
        Instant end = trip.endedAt() == null ? positions.get(positions.size() - 1).recordedAt() : trip.endedAt();
        if (Duration.between(trip.startedAt(), end).getSeconds() < MIN_DURATION_SECONDS) {
            return "Durée inférieure à 2 minutes";
        }
        if (distanceMeters(positions) < MIN_DISTANCE_M) {
            return "Distance inférieure à 500 m";
        }
        return null;
    }

    private Evaluation save(
            UUID id,
            UUID tripId,
            UUID rulesVersionId,
            EvaluationStatus status,
            Double globalScore,
            double coverage,
            int attempts,
            String reason,
            Instant evaluatedAt,
            List<CriterionScore> scores
    ) {
        return evaluations.save(new Evaluation(
                id, tripId, rulesVersionId, status, globalScore, coverage, attempts, reason, evaluatedAt, scores));
    }

    static double distanceMeters(List<TripPositionsLookup.TripPosition> positions) {
        double total = 0;
        for (int i = 1; i < positions.size(); i++) {
            total += haversine(positions.get(i - 1), positions.get(i));
        }
        return total;
    }

    private static double haversine(TripPositionsLookup.TripPosition first, TripPositionsLookup.TripPosition last) {
        double lat1 = Math.toRadians(first.latitude());
        double lat2 = Math.toRadians(last.latitude());
        double deltaLat = lat2 - lat1;
        double deltaLon = Math.toRadians(last.longitude() - first.longitude());
        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2)
                + Math.cos(lat1) * Math.cos(lat2) * Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2);
        return 6371000 * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    private static boolean isReliable(Reliability reliability) {
        return reliability == Reliability.ELEVEE || reliability == Reliability.MOYENNE;
    }

    private record Enrichment(List<EnrichedPosition> positions, boolean partial, double coverage) {
    }
}
