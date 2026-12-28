package cm.lightway.navigation_service.trip.infrastructure.services.audit;

import cm.lightway.navigation_service.shared.application.AuditRecorder;
import cm.lightway.navigation_service.trip.domain.entities.AuditLog;
import cm.lightway.navigation_service.trip.domain.repositories.AuditLogRepository;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
public class AuditRecorderImpl implements AuditRecorder {
    private final AuditLogRepository repository;

    public AuditRecorderImpl(AuditLogRepository repository) {
        this.repository = repository;
    }

    @Override
    public void record(String action, String targetType, String targetId, UUID authorId,
                       Map<String, Object> details) {
        repository.append(new AuditLog(UUID.randomUUID(), action, targetType, targetId, authorId, details));
    }
}
