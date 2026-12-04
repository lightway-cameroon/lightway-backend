package cm.lightway.auth.shared.domain;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Événement de domaine. Le métier ne connaît que cette forme ;
 * l'infrastructure le diffuse dans le processus, puis sur le bus.
 */
public abstract class DomainEvent {

    private final UUID eventId;
    private final String type;
    private final int version;
    private final Instant occurredAt;
    private final String correlationId;
    private final String ipAddress;

    protected DomainEvent(
            UUID eventId,
            String type,
            int version,
            Instant occurredAt,
            String correlationId,
            String ipAddress
    ) {
        this.eventId = eventId == null ? UUID.randomUUID() : eventId;
        this.type = type;
        this.version = version;
        this.occurredAt = occurredAt;
        this.correlationId = correlationId;
        this.ipAddress = ipAddress;
    }

    public UUID eventId() {
        return eventId;
    }

    public String type() {
        return type;
    }

    public int version() {
        return version;
    }

    public Instant occurredAt() {
        return occurredAt;
    }

    public String correlationId() {
        return correlationId;
    }

    public String ipAddress() {
        return ipAddress;
    }

    /**
     * Charge utile minimale publiée sur le bus. Aucun secret ni donnée personnelle superflue.
     */
    public abstract Map<String, Object> integrationData();
}
