package cm.lightway.utilisateurs.audit.application.usecases.queries.listauditentries;

import java.time.Instant;

public record ListAuditEntriesInput(
        String action,
        String targetType,
        Instant from,
        Instant to,
        int page,
        int size
) {
}
