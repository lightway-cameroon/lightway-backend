package cm.lightway.utilisateurs.user.application.usecases.queries.getuserbyid;

import cm.lightway.utilisateurs.user.application.ActiveAdministrator;
import cm.lightway.utilisateurs.user.application.UserDetails;
import cm.lightway.utilisateurs.user.domain.exceptions.UserNotFoundException;
import cm.lightway.utilisateurs.user.domain.repositories.UserRepository;

public final class GetUserById {

    private final UserRepository users;

    public GetUserById(UserRepository users) {
        this.users = users;
    }

    public GetUserByIdOutput execute(GetUserByIdInput input) {
        ActiveAdministrator.require(users, input.actorId());
        var user = users.findById(input.userId()).orElseThrow(() -> new UserNotFoundException(input.userId()));
        return new GetUserByIdOutput(UserDetails.from(user));
    }
}
