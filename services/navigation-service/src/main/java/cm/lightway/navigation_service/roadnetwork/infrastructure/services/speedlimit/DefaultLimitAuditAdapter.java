package cm.lightway.navigation_service.roadnetwork.infrastructure.services.speedlimit;

import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.DefaultLimitAudit;
import cm.lightway.navigation_service.shared.application.AuditRecorder;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class DefaultLimitAuditAdapter implements DefaultLimitAudit {

    private static final String ACTION = "ROAD_DEFAULT_LIMIT_UPDATED";
    private static final String TARGET_TYPE = "ROAD_DEFAULT_LIMIT";

    private final AuditRecorder auditRecorder;

    public DefaultLimitAuditAdapter(AuditRecorder auditRecorder) {
        this.auditRecorder = auditRecorder;
    }

    @Override
    public void record(RoadType roadType, int limitKmh, UUID authorId) {
        auditRecorder.record(ACTION, TARGET_TYPE, roadType.name(), authorId,
                Map.of("roadType", roadType.name(), "limitKmh", limitKmh));
    }
}
