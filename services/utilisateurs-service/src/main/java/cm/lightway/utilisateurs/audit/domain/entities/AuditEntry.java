package cm.lightway.utilisateurs.audit.domain.entities;

import cm.lightway.utilisateurs.shared.domain.exception.DomainValidationException;

import java.time.Instant;
import java.util.UUID;

public final class AuditEntry {

    private final UUID id;
    private final UUID actorId;
    private final String actorRole;
    private final String action;
    private final String targetType;
    private final String targetId;
    private final String details;
    private final String ipAddress;
    private final Instant occurredAt;

    public AuditEntry(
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
        if (action == null || action.isBlank()) {
            throw new DomainValidationException("L'action d'audit est obligatoire");
        }
        if (targetType == null || targetType.isBlank()) {
            throw new DomainValidationException("Le type de cible est obligatoire");
        }
        if (occurredAt == null) {
            throw new DomainValidationException("La date d'audit est obligatoire");
        }
        this.id = id;
        this.actorId = actorId;
        this.actorRole = actorRole;
        this.action = action;
        this.targetType = targetType;
        this.targetId = targetId;
        this.details = details;
        this.ipAddress = ipAddress;
        this.occurredAt = occurredAt;
    }

    public UUID id() {
        return id;
    }

    public UUID actorId() {
        return actorId;
    }

    public String actorRole() {
        return actorRole;
    }

    public String action() {
        return action;
    }

    public String targetType() {
        return targetType;
    }

    public String targetId() {
        return targetId;
    }

    public String details() {
        return details;
    }

    public String ipAddress() {
        return ipAddress;
    }

    public Instant occurredAt() {
        return occurredAt;
    }
}
