package cm.lightway.utilisateurs.user.application.usecases.commands.createadministrator;

import java.util.UUID;

public record CreateAdministratorInput(
        UUID actorId,
        String email,
        String name,
        String phone,
        String password,
        String correlationId,
        String ipAddress
) {
}
