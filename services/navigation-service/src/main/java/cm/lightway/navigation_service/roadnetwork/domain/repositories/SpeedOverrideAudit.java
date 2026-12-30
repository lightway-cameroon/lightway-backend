package cm.lightway.navigation_service.roadnetwork.domain.repositories;

import java.util.Map;
import java.util.UUID;

public interface SpeedOverrideAudit {

    void record(String action, UUID overrideId, UUID authorId, Map<String, Object> details);
}