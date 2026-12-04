package cm.lightway.auth.passwordreset.domain.events;

import cm.lightway.auth.shared.domain.DomainEvent;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

abstract class BasePasswordEvent extends DomainEvent {

    private final UUID userId;
    private final String emailHash;

    protected BasePasswordEvent(
            UUID eventId,
            String type,
            Instant occurredAt,
            String correlationId,
            String ipAddress,
            UUID userId,
            String emailHash
    ) {
        super(eventId, type, 1, occurredAt, correlationId, ipAddress);
        this.userId = userId;
        this.emailHash = emailHash;
    }

    public UUID userId() {
        return userId;
    }

    public String emailHash() {
        return emailHash;
    }

    @Override
    public Map<String, Object> integrationData() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("userId", userId.toString());
        if (emailHash != null) {
            data.put("emailHash", emailHash);
        }
        if (ipAddress() != null) {
            data.put("ipAddress", ipAddress());
        }
        return data;
    }
}
