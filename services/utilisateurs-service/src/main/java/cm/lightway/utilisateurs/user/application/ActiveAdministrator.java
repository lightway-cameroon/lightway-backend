package cm.lightway.utilisateurs.user.application;

import cm.lightway.utilisateurs.user.domain.entities.User;
import cm.lightway.utilisateurs.user.domain.enums.AccountStatus;
import cm.lightway.utilisateurs.user.domain.enums.Role;
import cm.lightway.utilisateurs.user.domain.exceptions.ForbiddenOperationException;
import cm.lightway.utilisateurs.user.domain.repositories.UserRepository;

import java.util.UUID;

public final class ActiveAdministrator {

    private ActiveAdministrator() {
    }

    public static User require(UserRepository users, UUID actorId) {
        if (actorId == null) {
            throw new ForbiddenOperationException("Action réservée à un administrateur actif");
        }
        User actor = users.findById(actorId)
                .orElseThrow(() -> new ForbiddenOperationException("Action réservée à un administrateur actif"));
        if (!isStaff(actor.role()) || actor.status() != AccountStatus.ACTIF) {
            throw new ForbiddenOperationException("Action réservée à un administrateur actif");
        }
        return actor;
    }

    public static boolean isStaff(Role role) {
        return role == Role.ADMINISTRATEUR || role == Role.SUPER_ADMINISTRATEUR;
    }
}
