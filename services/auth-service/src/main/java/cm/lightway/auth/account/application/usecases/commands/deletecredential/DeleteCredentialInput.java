package cm.lightway.auth.account.application.usecases.commands.deletecredential;

import java.time.Instant;
import java.util.UUID;

public record DeleteCredentialInput(
        UUID userId,
        Instant occurredAt
) {
}
