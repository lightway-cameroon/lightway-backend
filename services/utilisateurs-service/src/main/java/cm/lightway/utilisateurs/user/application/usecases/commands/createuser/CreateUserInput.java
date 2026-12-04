package cm.lightway.utilisateurs.user.application.usecases.commands.createuser;

import cm.lightway.utilisateurs.user.domain.enums.Role;

public record CreateUserInput(
        String email,
        String name,
        String phone,
        Role role,
        String correlationId,
        String ipAddress
) {
}
