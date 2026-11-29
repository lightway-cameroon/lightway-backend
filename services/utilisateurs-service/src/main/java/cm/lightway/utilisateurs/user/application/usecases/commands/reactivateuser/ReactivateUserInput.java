package cm.lightway.utilisateurs.user.application.usecases.commands.reactivateuser;

import java.util.UUID;

public record ReactivateUserInput(
        UUID userId,
        UUID actorId,
        String correlationId,
        String ipAddress
) {
}
