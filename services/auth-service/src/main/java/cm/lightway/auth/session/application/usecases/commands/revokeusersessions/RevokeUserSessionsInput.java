package cm.lightway.auth.session.application.usecases.commands.revokeusersessions;

import java.time.Instant;
import java.util.UUID;

public record RevokeUserSessionsInput(UUID userId, Instant revokedAt) {
}
