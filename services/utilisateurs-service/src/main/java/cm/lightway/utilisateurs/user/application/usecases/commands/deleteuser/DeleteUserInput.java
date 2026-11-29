package cm.lightway.utilisateurs.user.application.usecases.commands.deleteuser;

import java.util.UUID;

public record DeleteUserInput(
        UUID userId,
        UUID actorId,
        boolean compensation,
        String correlationId,
        String ipAddress
) {
}
