package cm.lightway.utilisateurs.audit.application;

import java.time.Instant;
import java.util.UUID;

public record AuditEntryDetails(
        UUID id,
        UUID actorId,
        String actorRole,
        String action,
        String targetType,
        String targetId,
        String details,
        String ipAddress,
        Instant occurredAt
) {
}
