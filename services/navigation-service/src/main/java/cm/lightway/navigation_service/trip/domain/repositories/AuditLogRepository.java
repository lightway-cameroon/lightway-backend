package cm.lightway.navigation_service.trip.domain.repositories;

import cm.lightway.navigation_service.trip.domain.entities.AuditLog;

public interface AuditLogRepository {
    void append(AuditLog entry);
}
