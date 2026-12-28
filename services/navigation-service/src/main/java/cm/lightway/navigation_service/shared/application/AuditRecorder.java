package cm.lightway.navigation_service.shared.application;

import java.util.Map;
import java.util.UUID;

public interface AuditRecorder {
    void record(String action, String targetType, String targetId, UUID authorId,
                Map<String, Object> details);
}
