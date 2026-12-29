package cm.lightway.navigation_service.scoring.domain.repositories;

import cm.lightway.navigation_service.scoring.domain.entities.RulesVersion;

import java.util.Optional;
import java.util.UUID;

public interface RulesVersionRepository {

    RulesVersion save(RulesVersion version);

    Optional<RulesVersion> findById(UUID id);

    Optional<RulesVersion> findActive();

    boolean existsAny();
}
