package cm.lightway.utilisateurs.user.infrastructure.api.requests;

import cm.lightway.utilisateurs.user.domain.enums.Role;
import jakarta.validation.constraints.NotNull;

public record AssignRoleRequest(@NotNull(message = "Le rôle est obligatoire") Role role) {
}
