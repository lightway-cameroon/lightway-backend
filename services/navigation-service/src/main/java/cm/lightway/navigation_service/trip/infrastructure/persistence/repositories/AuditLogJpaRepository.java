package cm.lightway.navigation_service.trip.infrastructure.persistence.repositories;

import cm.lightway.navigation_service.trip.infrastructure.persistence.entities.AuditLogModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AuditLogJpaRepository extends JpaRepository<AuditLogModel, UUID> {
}
