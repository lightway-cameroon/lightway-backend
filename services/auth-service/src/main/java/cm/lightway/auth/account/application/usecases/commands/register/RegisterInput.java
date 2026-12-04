package cm.lightway.auth.account.application.usecases.commands.register;

import cm.lightway.auth.account.domain.enums.Role;

public record RegisterInput(
        String email,
        String name,
        String phone,
        String password,
        Role role,
        String correlationId,
        String ipAddress
) {
}
