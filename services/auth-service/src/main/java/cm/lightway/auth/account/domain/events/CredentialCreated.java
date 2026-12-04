package cm.lightway.auth.account.domain.events;

import cm.lightway.auth.shared.domain.DomainEvent;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public final class CredentialCreated extends DomainEvent {

    public static final String TYPE = "internal.credential-created";

    private final UUID userId;
    private final String role;

    public CredentialCreated(
            UUID eventId,
            Instant occurredAt,
            String correlationId,
            String ipAddress,
            UUID userId,
            String role
    ) {
        super(eventId, TYPE, 1, occurredAt, correlationId, ipAddress);
        this.userId = userId;
        this.role = role;
    }

    public UUID userId() {
        return userId;
    }

    public String role() {
        return role;
    }

    @Override
    public Map<String, Object> integrationData() {
        return Map.of("userId", userId.toString(), "role", role);
    }
}
