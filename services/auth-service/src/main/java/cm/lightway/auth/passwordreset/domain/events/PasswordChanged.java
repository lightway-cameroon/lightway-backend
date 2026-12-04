package cm.lightway.auth.passwordreset.domain.events;

import java.time.Instant;
import java.util.UUID;

public final class PasswordChanged extends BasePasswordEvent {

    public static final String TYPE = "auth.password-changed";

    public PasswordChanged(
            UUID eventId,
            Instant occurredAt,
            String correlationId,
            String ipAddress,
            UUID userId,
            String emailHash
    ) {
        super(eventId, TYPE, occurredAt, correlationId, ipAddress, userId, emailHash);
    }
}
