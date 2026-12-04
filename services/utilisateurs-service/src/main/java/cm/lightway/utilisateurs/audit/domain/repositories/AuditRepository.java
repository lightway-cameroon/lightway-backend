package cm.lightway.utilisateurs.audit.domain.repositories;

import cm.lightway.utilisateurs.audit.domain.entities.AuditEntry;
import cm.lightway.utilisateurs.shared.domain.PageResult;

public interface AuditRepository {

    void append(AuditEntry entry);

    PageResult<AuditEntry> search(AuditSearchCriteria criteria);
}
