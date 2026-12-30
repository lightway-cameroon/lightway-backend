package cm.lightway.navigation_service.roadnetwork.infrastructure.services.speedlimit;

import cm.lightway.navigation_service.roadnetwork.domain.repositories.SpeedOverrideAudit;
import cm.lightway.navigation_service.shared.application.AuditRecorder;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class SpeedOverrideAuditAdapter implements SpeedOverrideAudit {

    private static final String TARGET_TYPE = "ROAD_SPEED_OVERRIDE";

    private final AuditRecorder auditRecorder;

    public SpeedOverrideAuditAdapter(AuditRecorder auditRecorder) {
        this.auditRecorder = auditRecorder;
    }

    @Override
    public void record(String action, UUID overrideId, UUID authorId, Map<String, Object> details) {
        auditRecorder.record(action, TARGET_TYPE, overrideId.toString(), authorId, details);
    }
}
