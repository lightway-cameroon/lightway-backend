package cm.lightway.auth.passwordreset.domain.events;

import java.time.Instant;
import java.util.UUID;

public final class PasswordResetRequested extends BasePasswordEvent {

    public static final String TYPE = "auth.password-reset-requested";

    public PasswordResetRequested(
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
