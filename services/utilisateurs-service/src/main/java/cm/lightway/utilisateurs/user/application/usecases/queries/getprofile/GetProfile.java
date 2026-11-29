package cm.lightway.utilisateurs.user.application.usecases.queries.getprofile;

import cm.lightway.utilisateurs.user.application.UserDetails;
import cm.lightway.utilisateurs.user.domain.entities.User;
import cm.lightway.utilisateurs.user.domain.enums.AccountStatus;
import cm.lightway.utilisateurs.user.domain.exceptions.ForbiddenOperationException;
import cm.lightway.utilisateurs.user.domain.exceptions.UserNotFoundException;
import cm.lightway.utilisateurs.user.domain.repositories.UserRepository;

public final class GetProfile {

    private final UserRepository users;

    public GetProfile(UserRepository users) {
        this.users = users;
    }

    public GetProfileOutput execute(GetProfileInput input) {
        User user = users.findById(input.userId()).orElseThrow(() -> new UserNotFoundException(input.userId()));
        if (user.status() == AccountStatus.SUPPRIME) {
            throw new ForbiddenOperationException("Ce compte est supprimé");
        }
        return new GetProfileOutput(UserDetails.from(user));
    }
}
