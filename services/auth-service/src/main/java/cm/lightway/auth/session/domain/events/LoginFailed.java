package cm.lightway.auth.session.domain.events;

import cm.lightway.auth.shared.domain.DomainEvent;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public final class LoginFailed extends DomainEvent {

    public static final String TYPE = "auth.login-failed";

    private final String emailHash;

    public LoginFailed(
            UUID eventId,
            Instant occurredAt,
            String correlationId,
            String ipAddress,
            String emailHash
    ) {
        super(eventId, TYPE, 1, occurredAt, correlationId, ipAddress);
        this.emailHash = emailHash;
    }

    public String emailHash() {
        return emailHash;
    }

    @Override
    public Map<String, Object> integrationData() {
        Map<String, Object> data = new LinkedHashMap<>();
        if (emailHash != null) {
            data.put("emailHash", emailHash);
        }
        if (ipAddress() != null) {
            data.put("ipAddress", ipAddress());
        }
        return data;
    }
}
