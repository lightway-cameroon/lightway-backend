package cm.lightway.utilisateurs.user.application.usecases.commands.assignrole;

import cm.lightway.utilisateurs.user.domain.entities.User;
import cm.lightway.utilisateurs.user.domain.enums.Role;
import cm.lightway.utilisateurs.user.domain.exceptions.ForbiddenOperationException;
import cm.lightway.utilisateurs.user.domain.exceptions.UserNotFoundException;
import cm.lightway.utilisateurs.user.domain.repositories.UserRepository;

import java.time.Clock;

public final class AssignRole {

    private final UserRepository users;
    private final Clock clock;

    public AssignRole(UserRepository users, Clock clock) {
        this.users = users;
        this.clock = clock;
    }

    public void execute(AssignRoleInput input) {
        if (input.role() != Role.SUPER_ADMINISTRATEUR) {
            throw new ForbiddenOperationException("Seule la promotion au rôle de super administrateur est autorisée");
        }
        User user = users.findById(input.userId())
                .orElseThrow(() -> new UserNotFoundException(input.userId()));
        user.assignRole(input.role(), clock.instant());
        users.save(user);
    }
}
