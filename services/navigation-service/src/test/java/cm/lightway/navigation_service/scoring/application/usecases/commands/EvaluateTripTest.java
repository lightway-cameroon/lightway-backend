package cm.lightway.navigation_service.scoring.application.usecases.commands;

import cm.lightway.navigation_service.scoring.domain.criterion.SpeedCriterion;
import cm.lightway.navigation_service.scoring.domain.entities.Evaluation;
import cm.lightway.navigation_service.scoring.domain.entities.RuleCriterion;
import cm.lightway.navigation_service.scoring.domain.entities.RulesVersion;
import cm.lightway.navigation_service.scoring.domain.enums.EvaluationStatus;
import cm.lightway.navigation_service.scoring.domain.enums.RulesVersionStatus;
import cm.lightway.navigation_service.scoring.domain.repositories.EvaluationRepository;
import cm.lightway.navigation_service.scoring.domain.repositories.RulesVersionRepository;
import cm.lightway.navigation_service.shared.application.SpeedLimitLookup;
import cm.lightway.navigation_service.shared.application.TripPositionsLookup;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;
import cm.lightway.navigation_service.shared.domain.enums.Coverage;
import cm.lightway.navigation_service.shared.domain.enums.LimitSource;
import cm.lightway.navigation_service.shared.domain.enums.Reliability;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.InputStream;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EvaluateTripTest {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    private InMemoryTripPositionsLookup trips;
    private InMemoryRulesVersionRepository rulesVersions;
    private InMemoryEvaluationRepository evaluations;
    private EvaluateTrip engine;

    @BeforeEach
    void setUp() {
        trips = new InMemoryTripPositionsLookup();
        rulesVersions = new InMemoryRulesVersionRepository();
        evaluations = new InMemoryEvaluationRepository();
        Instant now = Instant.parse("2026-12-28T09:00:00Z");
        rulesVersions.save(new RulesVersion(
                UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb1"),
                1,
                RulesVersionStatus.ACTIVE,
                now,
                now,
                List.of(new RuleCriterion(SpeedCriterion.CODE, true, 1, Map.of()))
        ));
    }

    @Test
    void simulatedTripProducesAScore() throws Exception {
        Fixture fixture = load("trip-no-speeding.json");
        engine = engine(fixture);

        Evaluation evaluation = engine.evaluate(fixture.tripId());

        assertEquals(EvaluationStatus.CALCULE, evaluation.status());
        assertNotNull(evaluation.globalScore());
        assertEquals(100.0, evaluation.globalScore());
        assertEquals(0, evaluation.criterionScores().get(0).facts().size());
    }

    @Test
    void briefSpeedingDoesNotCreateAFact() throws Exception {
        Fixture fixture = load("trip-brief-speeding.json");
        engine = engine(fixture);

        Evaluation evaluation = engine.evaluate(fixture.tripId());

        assertEquals(EvaluationStatus.CALCULE, evaluation.status());
        assertEquals(0, evaluation.criterionScores().get(0).facts().size());
    }

    @Test
    void prolongedSpeedingProducesAScoreBelowOneHundred() throws Exception {
        Fixture fixture = load("trip-prolonged-speeding.json");
        engine = engine(fixture);

        Evaluation evaluation = engine.evaluate(fixture.tripId());

        assertEquals(EvaluationStatus.CALCULE, evaluation.status());
        assertEquals(1, evaluation.criterionScores().get(0).facts().size());
        assertTrue(evaluation.globalScore() < 100);
    }

    @Test
    void unknownLimitsLeaveTheTripWithoutAScore() throws Exception {
        Fixture fixture = load("trip-segment-without-limit.json");
        engine = engine(fixture);

        Evaluation evaluation = engine.evaluate(fixture.tripId());

        assertEquals(EvaluationStatus.NON_EVALUABLE, evaluation.status());
        assertEquals(false, evaluation.criterionScores().get(0).evaluated());
    }

    @Test
    void impreciseGpsLeavesTheCriterionUnevaluated() throws Exception {
        Fixture fixture = load("trip-imprecise-gps.json");
        engine = engine(fixture);

        Evaluation evaluation = engine.evaluate(fixture.tripId());

        assertEquals(EvaluationStatus.NON_EVALUABLE, evaluation.status());
        assertEquals(false, evaluation.criterionScores().get(0).evaluated());
    }

    @Test
    void cancelledTripIsNeverEvaluated() {
        UUID tripId = UUID.randomUUID();
        trips.put(new TripPositionsLookup.TripSnapshot(
                tripId, UUID.randomUUID(), "ANNULE",
                Instant.parse("2026-12-28T08:00:00Z"),
                Instant.parse("2026-12-28T08:02:29Z")), List.of());
        engine = new EvaluateTrip(
                trips,
                points -> new SpeedLimitLookup.Result(List.of(), Coverage.COMPLETE),
                rulesVersions,
                evaluations,
                List.of(new SpeedCriterion()),
                Clock.fixed(Instant.parse("2026-12-28T09:00:00Z"), ZoneOffset.UTC)
        );

        Evaluation evaluation = engine.evaluate(tripId);

        assertEquals(EvaluationStatus.NON_EVALUABLE, evaluation.status());
        assertEquals("Un trajet annulé n'est jamais évalué", evaluation.reason());
    }

    private EvaluateTrip engine(Fixture fixture) {
        trips.put(fixture.snapshot(), fixture.positions());
        return new EvaluateTrip(
                trips,
                fixture.lookup(),
                rulesVersions,
                evaluations,
                List.of(new SpeedCriterion()),
                Clock.fixed(Instant.parse("2026-12-28T09:00:00Z"), ZoneOffset.UTC)
        );
    }

    private static Fixture load(String name) throws Exception {
        try (InputStream input = EvaluateTripTest.class.getResourceAsStream("/fixtures/" + name)) {
            JsonNode trip = JSON.readTree(input);
            UUID tripId = UUID.fromString(trip.path("tripId").asString());
            UUID userId = UUID.fromString(trip.path("userId").asString());
            Instant startedAt = Instant.parse(trip.path("startedAt").asString());
            Instant endedAt = Instant.parse(trip.path("endedAt").asString());
            Integer limitKmh = trip.path("limitKmh").isNull() ? null : trip.path("limitKmh").asInt();
            LimitSource source = LimitSource.valueOf(trip.path("source").asString());
            Reliability reliability = Reliability.valueOf(trip.path("reliability").asString());
            List<TripPositionsLookup.TripPosition> positions = new ArrayList<>();
            for (JsonNode point : trip.path("points")) {
                positions.add(new TripPositionsLookup.TripPosition(
                        point.path("seq").asInt(),
                        Instant.parse(point.path("recordedAt").asString()),
                        point.path("latitude").asDouble(),
                        point.path("longitude").asDouble(),
                        point.path("speedKmh").asDouble(),
                        point.path("accuracyM").asDouble(),
                        point.path("headingDeg").asDouble(),
                        Map.of()
                ));
            }
            return new Fixture(
                    tripId,
                    new TripPositionsLookup.TripSnapshot(tripId, userId, "TERMINE", startedAt, endedAt),
                    positions,
                    new FixedSpeedLimitLookup(limitKmh, source, reliability)
            );
        }
    }

    private record Fixture(
            UUID tripId,
            TripPositionsLookup.TripSnapshot snapshot,
            List<TripPositionsLookup.TripPosition> positions,
            SpeedLimitLookup lookup
    ) {
    }

    private record FixedSpeedLimitLookup(Integer limitKmh, LimitSource source, Reliability reliability)
            implements SpeedLimitLookup {
        @Override
        public Result lookup(List<GeoPoint> points) {
            List<Limit> limits = points.stream()
                    .map(point -> new Limit(limitKmh, source, reliability, null, null))
                    .toList();
            return new Result(limits, Coverage.COMPLETE);
        }
    }

    private static final class InMemoryTripPositionsLookup implements TripPositionsLookup {
        private final Map<UUID, TripSnapshot> snapshots = new HashMap<>();
        private final Map<UUID, List<TripPosition>> positions = new HashMap<>();

        void put(TripSnapshot snapshot, List<TripPosition> tripPositions) {
            snapshots.put(snapshot.tripId(), snapshot);
            positions.put(snapshot.tripId(), tripPositions);
        }

        @Override
        public Optional<TripSnapshot> findTrip(UUID tripId) {
            return Optional.ofNullable(snapshots.get(tripId));
        }

        @Override
        public List<TripPosition> positions(UUID tripId) {
            return positions.getOrDefault(tripId, List.of());
        }

        @Override
        public List<UUID> endedTripIds() {
            return snapshots.values().stream()
                    .filter(snapshot -> "TERMINE".equals(snapshot.status()))
                    .map(TripSnapshot::tripId)
                    .toList();
        }
    }

    private static final class InMemoryRulesVersionRepository implements RulesVersionRepository {
        private final Map<UUID, RulesVersion> versions = new HashMap<>();

        @Override
        public RulesVersion save(RulesVersion version) {
            versions.put(version.id(), version);
            return version;
        }

        @Override
        public Optional<RulesVersion> findById(UUID id) {
            return Optional.ofNullable(versions.get(id));
        }

        @Override
        public Optional<RulesVersion> findActive() {
            return versions.values().stream()
                    .filter(version -> version.status() == RulesVersionStatus.ACTIVE)
                    .findFirst();
        }

        @Override
        public List<RulesVersion> findAllOrderedByVersionNumberDesc() {
            return versions.values().stream()
                    .sorted((a, b) -> Integer.compare(b.versionNumber(), a.versionNumber()))
                    .toList();
        }

        @Override
        public int nextVersionNumber() {
            return versions.values().stream().mapToInt(RulesVersion::versionNumber).max().orElse(0) + 1;
        }

        @Override
        public boolean existsAny() {
            return !versions.isEmpty();
        }
    }

    private static final class InMemoryEvaluationRepository implements EvaluationRepository {
        private final Map<String, Evaluation> evaluations = new HashMap<>();

        @Override
        public Evaluation save(Evaluation evaluation) {
            evaluations.put(evaluation.tripId() + ":" + evaluation.rulesVersionId(), evaluation);
            return evaluation;
        }

        @Override
        public Optional<Evaluation> findByTripIdAndRulesVersionId(UUID tripId, UUID rulesVersionId) {
            return Optional.ofNullable(evaluations.get(tripId + ":" + rulesVersionId));
        }
    }
}
