package cm.lightway.utilisateurs.audit.infrastructure.api.responses;

import cm.lightway.utilisateurs.audit.application.AuditEntryDetails;

import java.time.Instant;
import java.util.UUID;

public record AuditEntryResponse(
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

    public static AuditEntryResponse from(AuditEntryDetails entry) {
        return new AuditEntryResponse(
                entry.id(),
                entry.actorId(),
                entry.actorRole(),
                entry.action(),
                entry.targetType(),
                entry.targetId(),
                entry.details(),
                entry.ipAddress(),
                entry.occurredAt()
        );
    }
}
