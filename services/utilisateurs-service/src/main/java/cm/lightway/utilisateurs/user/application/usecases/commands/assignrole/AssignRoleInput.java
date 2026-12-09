package cm.lightway.utilisateurs.user.application.usecases.commands.assignrole;

import cm.lightway.utilisateurs.user.domain.enums.Role;

import java.util.UUID;

public record AssignRoleInput(UUID userId, Role role) {
}
