package cm.lightway.utilisateurs.audit.domain.repositories;

import cm.lightway.utilisateurs.shared.domain.PageQuery;

import java.time.Instant;

public record AuditSearchCriteria(
        String action,
        String targetType,
        Instant from,
        Instant to,
        PageQuery page
) {
}
