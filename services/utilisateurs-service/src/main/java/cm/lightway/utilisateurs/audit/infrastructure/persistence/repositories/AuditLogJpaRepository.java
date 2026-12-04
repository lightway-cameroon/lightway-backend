package cm.lightway.utilisateurs.audit.infrastructure.persistence.repositories;

import cm.lightway.utilisateurs.audit.infrastructure.persistence.entities.AuditLogModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

public interface AuditLogJpaRepository extends JpaRepository<AuditLogModel, UUID>, JpaSpecificationExecutor<AuditLogModel> {
}
