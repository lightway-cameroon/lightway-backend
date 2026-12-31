package cm.lightway.navigation_service.scoring.application.usecases.commands.requestrecompute;

import cm.lightway.navigation_service.scoring.domain.criterion.SpeedCriterion;
import cm.lightway.navigation_service.scoring.domain.entities.RecomputeJob;
import cm.lightway.navigation_service.scoring.domain.entities.RuleCriterion;
import cm.lightway.navigation_service.scoring.domain.entities.RulesVersion;
import cm.lightway.navigation_service.scoring.domain.enums.RecomputeJobStatus;
import cm.lightway.navigation_service.scoring.domain.enums.RulesVersionStatus;
import cm.lightway.navigation_service.scoring.domain.exception.InvalidRulesVersionException;
import cm.lightway.navigation_service.scoring.domain.repositories.RecomputeJobRepository;
import cm.lightway.navigation_service.scoring.domain.repositories.RulesVersionAudit;
import cm.lightway.navigation_service.scoring.domain.repositories.RulesVersionRepository;
import cm.lightway.navigation_service.shared.application.TripPositionsLookup;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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
import static org.junit.jupiter.api.Assertions.assertThrows;

class RequestRecomputeTest {

    private static final UUID VERSION_ID = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb1");
    private static final UUID TRIP_A = UUID.fromString("cccccccc-cccc-cccc-cccc-ccccccccccc1");
    private static final UUID TRIP_B = UUID.fromString("cccccccc-cccc-cccc-cccc-ccccccccccc2");

    private InMemoryRulesVersionRepository versions;
    private InMemoryRecomputeJobRepository jobs;
    private RecordingAudit audit;
    private RequestRecompute useCase;

    @BeforeEach
    void setUp() {
        versions = new InMemoryRulesVersionRepository();
        jobs = new InMemoryRecomputeJobRepository();
        audit = new RecordingAudit();
        versions.save(new RulesVersion(
                VERSION_ID, 1, RulesVersionStatus.ACTIVE,
                Instant.parse("2026-12-28T09:00:00Z"), Instant.parse("2026-12-28T09:00:00Z"),
                List.of(new RuleCriterion(SpeedCriterion.CODE, true, 1, Map.of()))));
        useCase = new RequestRecompute(
                versions,
                jobs,
                new FixedTripLookup(List.of(TRIP_A, TRIP_B)),
                audit,
                Clock.fixed(Instant.parse("2026-12-31T12:00:00Z"), ZoneOffset.UTC));
    }

    @Test
    void createsPendingJobForExplicitTrips() {
        var result = useCase.execute(new RequestRecomputeInput(
                VERSION_ID, List.of(TRIP_A), UUID.fromString("11111111-1111-1111-1111-111111111111")));

        assertEquals(RecomputeJobStatus.EN_ATTENTE, result.job().status());
        assertEquals(1, result.job().totalTrips());
        assertEquals(List.of(TRIP_A), result.job().tripIds());
        assertEquals("RECOMPUTE_REQUESTED", audit.actions.get(0));
    }

    @Test
    void usesAllEndedTripsWhenListIsEmpty() {
        var result = useCase.execute(new RequestRecomputeInput(
                VERSION_ID, List.of(), UUID.randomUUID()));

        assertEquals(2, result.job().totalTrips());
        assertEquals(List.of(TRIP_A, TRIP_B), result.job().tripIds());
    }

    @Test
    void rejectsWhenNoTrips() {
        useCase = new RequestRecompute(
                versions, jobs, new FixedTripLookup(List.of()), audit,
                Clock.fixed(Instant.parse("2026-12-31T12:00:00Z"), ZoneOffset.UTC));

        assertThrows(InvalidRulesVersionException.class, () -> useCase.execute(
                new RequestRecomputeInput(VERSION_ID, List.of(), UUID.randomUUID())));
    }

    private static final class FixedTripLookup implements TripPositionsLookup {
        private final List<UUID> ended;

        private FixedTripLookup(List<UUID> ended) {
            this.ended = List.copyOf(ended);
        }

        @Override
        public Optional<TripSnapshot> findTrip(UUID tripId) {
            return Optional.empty();
        }

        @Override
        public List<TripPosition> positions(UUID tripId) {
            return List.of();
        }

        @Override
        public List<UUID> endedTripIds() {
            return ended;
        }
    }

    private static final class RecordingAudit implements RulesVersionAudit {
        private final List<String> actions = new ArrayList<>();

        @Override
        public void record(String action, UUID targetId, UUID authorId, Map<String, Object> details) {
            actions.add(action);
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
            return List.copyOf(versions.values());
        }

        @Override
        public int nextVersionNumber() {
            return versions.size() + 1;
        }

        @Override
        public boolean existsAny() {
            return !versions.isEmpty();
        }
    }

    private static final class InMemoryRecomputeJobRepository implements RecomputeJobRepository {
        private final Map<UUID, RecomputeJob> jobs = new HashMap<>();

        @Override
        public RecomputeJob save(RecomputeJob job) {
            jobs.put(job.id(), job);
            return job;
        }

        @Override
        public Optional<RecomputeJob> findById(UUID id) {
            return Optional.ofNullable(jobs.get(id));
        }
    }
}
