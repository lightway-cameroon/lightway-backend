package cm.lightway.utilisateurs.user.application;

import cm.lightway.utilisateurs.user.domain.entities.User;
import cm.lightway.utilisateurs.user.domain.enums.Role;
import cm.lightway.utilisateurs.user.domain.exceptions.ForbiddenOperationException;
import cm.lightway.utilisateurs.user.domain.repositories.UserRepository;

import java.util.UUID;

public final class ActiveSuperAdministrator {

    private ActiveSuperAdministrator() {
    }

    public static User require(UserRepository users, UUID actorId) {
        User actor = ActiveAdministrator.require(users, actorId);
        if (actor.role() != Role.SUPER_ADMINISTRATEUR) {
            throw new ForbiddenOperationException("Action réservée au super administrateur");
        }
        return actor;
    }
}
