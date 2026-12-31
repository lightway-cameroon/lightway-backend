package cm.lightway.navigation_service.scoring.application.usecases.commands.activaterulesversion;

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

class ActivateRulesVersionTest {

    private InMemoryRulesVersionRepository repository;
    private RecordingAudit audit;
    private ActivateRulesVersion useCase;

    @BeforeEach
    void setUp() {
        repository = new InMemoryRulesVersionRepository();
        audit = new RecordingAudit();
        useCase = new ActivateRulesVersion(
                repository,
                audit,
                Clock.fixed(Instant.parse("2026-12-31T11:00:00Z"), ZoneOffset.UTC));
    }

    @Test
    void activatesDraftAndArchivesPreviousActive() {
        UUID activeId = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1");
        UUID draftId = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa2");
        repository.save(new RulesVersion(
                activeId, 1, RulesVersionStatus.ACTIVE,
                Instant.parse("2026-12-28T09:00:00Z"), Instant.parse("2026-12-28T09:00:00Z"),
                List.of(new RuleCriterion(SpeedCriterion.CODE, true, 1, Map.of()))));
        repository.save(new RulesVersion(
                draftId, 2, RulesVersionStatus.BROUILLON,
                Instant.parse("2026-12-31T10:00:00Z"), null,
                List.of(new RuleCriterion(SpeedCriterion.CODE, true, 1, Map.of("toleranceKmh", 3)))));

        var result = useCase.execute(new ActivateRulesVersionInput(
                draftId, UUID.fromString("11111111-1111-1111-1111-111111111111")));

        assertEquals(RulesVersionStatus.ACTIVE, result.version().status());
        assertEquals(Instant.parse("2026-12-31T11:00:00Z"), result.version().activatedAt());
        assertEquals(RulesVersionStatus.ARCHIVEE, repository.findById(activeId).orElseThrow().status());
        assertEquals("RULES_VERSION_ACTIVATED", audit.actions.get(0));
    }

    @Test
    void rejectsArchivedVersion() {
        UUID id = UUID.randomUUID();
        repository.save(new RulesVersion(
                id, 1, RulesVersionStatus.ARCHIVEE,
                Instant.parse("2026-12-28T09:00:00Z"), Instant.parse("2026-12-28T09:00:00Z"),
                List.of(new RuleCriterion(SpeedCriterion.CODE, true, 1, Map.of()))));

        assertThrows(InvalidRulesVersionException.class, () -> useCase.execute(
                new ActivateRulesVersionInput(id, UUID.randomUUID())));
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
