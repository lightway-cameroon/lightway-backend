package cm.lightway.auth.account.application.usecases.commands.createstaffcredential;

import cm.lightway.auth.account.domain.enums.Role;

import java.util.UUID;

public record CreateStaffCredentialInput(
        UUID userId,
        String email,
        String password,
        Role role
) {
}
