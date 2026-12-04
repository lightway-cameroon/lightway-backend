package cm.lightway.utilisateurs.user.application.usecases.commands.suspenduser;

import java.util.UUID;

public record SuspendUserInput(
        UUID userId,
        UUID actorId,
        String reason,
        String correlationId,
        String ipAddress
) {
}
