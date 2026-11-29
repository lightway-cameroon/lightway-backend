package cm.lightway.utilisateurs.audit.application.usecases.commands.recordauditentry;

import java.time.Instant;
import java.util.UUID;

public record RecordAuditEntryInput(
        UUID eventId,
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
