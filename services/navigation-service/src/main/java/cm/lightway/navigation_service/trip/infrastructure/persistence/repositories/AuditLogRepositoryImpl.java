package cm.lightway.navigation_service.trip.infrastructure.persistence.repositories;

import cm.lightway.navigation_service.trip.domain.entities.AuditLog;
import cm.lightway.navigation_service.trip.domain.repositories.AuditLogRepository;
import cm.lightway.navigation_service.trip.infrastructure.persistence.entities.AuditLogModel;
import org.springframework.stereotype.Repository;

@Repository
public class AuditLogRepositoryImpl implements AuditLogRepository {
    private final AuditLogJpaRepository jpa;

    public AuditLogRepositoryImpl(AuditLogJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public void append(AuditLog entry) {
        AuditLogModel model = new AuditLogModel();
        model.setId(entry.getId());
        model.setAction(entry.getAction());
        model.setTargetType(entry.getTargetType());
        model.setTargetId(entry.getTargetId());
        model.setAuthorId(entry.getAuthorId());
        model.setDetails(entry.getDetails());
        model.setOccurredAt(entry.getOccurredAt());
        jpa.save(model);
    }
}
