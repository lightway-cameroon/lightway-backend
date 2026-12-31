package cm.lightway.navigation_service.scoring.infrastructure.services;

import cm.lightway.navigation_service.scoring.domain.repositories.RulesVersionAudit;
import cm.lightway.navigation_service.shared.application.AuditRecorder;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class RulesVersionAuditAdapter implements RulesVersionAudit {

    private static final String TARGET_TYPE = "RULES_VERSION";

    private final AuditRecorder auditRecorder;

    public RulesVersionAuditAdapter(AuditRecorder auditRecorder) {
        this.auditRecorder = auditRecorder;
    }

    @Override
    public void record(String action, UUID targetId, UUID authorId, Map<String, Object> details) {
        String targetType = "RECOMPUTE_REQUESTED".equals(action) ? "RECOMPUTE_JOB" : TARGET_TYPE;
        auditRecorder.record(action, targetType, targetId.toString(), authorId, details);
    }
}
