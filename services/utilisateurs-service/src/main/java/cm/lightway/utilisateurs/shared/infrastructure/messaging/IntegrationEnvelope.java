package cm.lightway.utilisateurs.shared.infrastructure.messaging;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record IntegrationEnvelope(
        UUID eventId,
        String type,
        int version,
        Instant occurredAt,
        String correlationId,
        String producer,
        Map<String, Object> data
) {
}
