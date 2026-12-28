package cm.lightway.navigation_service.trip.domain.repositories;

import cm.lightway.navigation_service.trip.domain.entities.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {
}
