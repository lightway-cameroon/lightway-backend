package cm.lightway.navigation_service.scoring.domain.repositories;

import java.util.Map;
import java.util.UUID;

public interface RulesVersionAudit {

    void record(String action, UUID targetId, UUID authorId, Map<String, Object> details);
}
