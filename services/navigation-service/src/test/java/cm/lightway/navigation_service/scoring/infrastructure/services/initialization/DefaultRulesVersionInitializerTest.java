package cm.lightway.navigation_service.scoring.infrastructure.services.initialization;

import cm.lightway.navigation_service.scoring.domain.entities.RulesVersion;
import cm.lightway.navigation_service.scoring.domain.enums.RulesVersionStatus;
import cm.lightway.navigation_service.scoring.domain.repositories.RulesVersionRepository;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultRulesVersionInitializerTest {

    @Test
    void insertsActiveSpeedRulesWhenRepositoryIsEmpty() {
        InMemoryRulesVersionRepository repository = new InMemoryRulesVersionRepository();
        DefaultRulesVersionInitializer initializer = new DefaultRulesVersionInitializer(
                repository,
                Clock.fixed(Instant.parse("2026-12-28T09:00:00Z"), ZoneOffset.UTC));

        initializer.run(null);

        RulesVersion active = repository.findActive().orElseThrow();
        assertEquals(1, active.versionNumber());
        assertEquals(RulesVersionStatus.ACTIVE, active.status());
        assertEquals("SPEED", active.criteria().get(0).criterionCode());
        assertTrue(active.criteria().get(0).enabled());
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
        public java.util.List<RulesVersion> findAllOrderedByVersionNumberDesc() {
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
