package cm.lightway.navigation_service.scoring.application.usecases.commands.createrulesversion;

import cm.lightway.navigation_service.scoring.domain.criterion.SpeedCriterion;
import cm.lightway.navigation_service.scoring.domain.entities.RuleCriterion;
import cm.lightway.navigation_service.scoring.domain.entities.RulesVersion;
import cm.lightway.navigation_service.scoring.domain.enums.RulesVersionStatus;
import cm.lightway.navigation_service.scoring.domain.exception.InvalidRulesVersionException;
import cm.lightway.navigation_service.scoring.domain.repositories.RulesVersionAudit;
import cm.lightway.navigation_service.scoring.domain.repositories.RulesVersionRepository;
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
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreateRulesVersionTest {

    private InMemoryRulesVersionRepository repository;
    private RecordingAudit audit;
    private CreateRulesVersion useCase;

    @BeforeEach
    void setUp() {
        repository = new InMemoryRulesVersionRepository();
        audit = new RecordingAudit();
        useCase = new CreateRulesVersion(
                repository,
                audit,
                List.of(new SpeedCriterion()),
                Clock.fixed(Instant.parse("2026-12-31T10:00:00Z"), ZoneOffset.UTC));
    }

    @Test
    void createsDraftVersionAndAudits() {
        var result = useCase.execute(new CreateRulesVersionInput(
                List.of(new RuleCriterion(SpeedCriterion.CODE, true, 1, Map.of("toleranceKmh", 8))),
                UUID.fromString("11111111-1111-1111-1111-111111111111")));

        assertEquals(RulesVersionStatus.BROUILLON, result.version().status());
        assertEquals(1, result.version().versionNumber());
        assertEquals(1, audit.actions.size());
        assertEquals("RULES_VERSION_CREATED", audit.actions.get(0));
    }

    @Test
    void rejectsUnknownCriterion() {
        assertThrows(InvalidRulesVersionException.class, () -> useCase.execute(new CreateRulesVersionInput(
                List.of(new RuleCriterion("UNKNOWN", true, 1, Map.of())),
                UUID.randomUUID())));
    }

    @Test
    void rejectsEmptyCriteria() {
        assertThrows(InvalidRulesVersionException.class, () -> useCase.execute(new CreateRulesVersionInput(
                List.of(), UUID.randomUUID())));
    }

    @Test
    void incrementsVersionNumber() {
        repository.save(new RulesVersion(
                UUID.randomUUID(), 3, RulesVersionStatus.ACTIVE,
                Instant.parse("2026-12-30T10:00:00Z"), Instant.parse("2026-12-30T10:00:00Z"),
                List.of(new RuleCriterion(SpeedCriterion.CODE, true, 1, Map.of()))));

        var result = useCase.execute(new CreateRulesVersionInput(
                List.of(new RuleCriterion(SpeedCriterion.CODE, true, 2, Map.of())),
                UUID.randomUUID()));

        assertEquals(4, result.version().versionNumber());
        assertTrue(result.version().criteria().get(0).enabled());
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
}
