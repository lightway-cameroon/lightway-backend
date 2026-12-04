package cm.lightway.auth.session.domain.events;

import cm.lightway.auth.shared.domain.DomainEvent;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public final class LoginSucceeded extends DomainEvent {

    public static final String TYPE = "auth.login-succeeded";

    private final UUID userId;
    private final String role;

    public LoginSucceeded(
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
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("userId", userId.toString());
        data.put("role", role);
        if (ipAddress() != null) {
            data.put("ipAddress", ipAddress());
        }
        return data;
    }
}
