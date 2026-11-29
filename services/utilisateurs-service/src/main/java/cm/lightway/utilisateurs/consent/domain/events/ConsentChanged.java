package cm.lightway.utilisateurs.consent.domain.events;

import cm.lightway.utilisateurs.shared.domain.DomainEvent;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public final class ConsentChanged extends DomainEvent {

    public static final String TYPE = "consent.changed";

    private final UUID userId;
    private final String purpose;
    private final boolean accepted;
    private final String textVersion;
    private final UUID consentId;

    public ConsentChanged(
            UUID eventId,
            Instant occurredAt,
            String correlationId,
            String ipAddress,
            UUID userId,
            String purpose,
            boolean accepted,
            String textVersion,
            UUID consentId
    ) {
        super(eventId, TYPE, 1, occurredAt, correlationId, ipAddress);
        this.userId = userId;
        this.purpose = purpose;
        this.accepted = accepted;
        this.textVersion = textVersion;
        this.consentId = consentId;
    }

    public UUID userId() {
        return userId;
    }

    public String purpose() {
        return purpose;
    }

    public boolean accepted() {
        return accepted;
    }

    public String textVersion() {
        return textVersion;
    }

    public UUID consentId() {
        return consentId;
    }

    @Override
    public Map<String, Object> integrationData() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("userId", userId.toString());
        data.put("purpose", purpose);
        data.put("accepted", accepted);
        data.put("textVersion", textVersion);
        return data;
    }
}
