package cm.lightway.utilisateurs.user.application.usecases.commands.createadministrator;

import cm.lightway.utilisateurs.user.application.ActiveSuperAdministrator;
import cm.lightway.utilisateurs.user.application.gateways.AdministratorCredentialGateway;
import cm.lightway.utilisateurs.user.application.usecases.commands.createuser.CreateUser;
import cm.lightway.utilisateurs.user.application.usecases.commands.createuser.CreateUserInput;
import cm.lightway.utilisateurs.user.application.usecases.commands.deleteuser.DeleteUser;
import cm.lightway.utilisateurs.user.application.usecases.commands.deleteuser.DeleteUserInput;
import cm.lightway.utilisateurs.user.domain.enums.Role;
import cm.lightway.utilisateurs.user.domain.repositories.UserRepository;

public final class CreateAdministrator {

    private final UserRepository users;
    private final CreateUser createUser;
    private final DeleteUser deleteUser;
    private final AdministratorCredentialGateway credentials;

    public CreateAdministrator(
            UserRepository users,
            CreateUser createUser,
            DeleteUser deleteUser,
            AdministratorCredentialGateway credentials
    ) {
        this.users = users;
        this.createUser = createUser;
        this.deleteUser = deleteUser;
        this.credentials = credentials;
    }

    public CreateAdministratorOutput execute(CreateAdministratorInput input) {
        ActiveSuperAdministrator.require(users, input.actorId());
        var created = createUser.execute(new CreateUserInput(
                input.email(),
                input.name(),
                input.phone(),
                Role.ADMINISTRATEUR,
                input.correlationId(),
                input.ipAddress()
        ));
        try {
            credentials.create(
                    created.user().id(),
                    created.user().email(),
                    input.password(),
                    input.correlationId()
            );
        } catch (RuntimeException failure) {
            compensate(created.user().id(), input);
            throw failure;
        }
        return new CreateAdministratorOutput(created.user());
    }

    private void compensate(java.util.UUID userId, CreateAdministratorInput input) {
        try {
            deleteUser.execute(new DeleteUserInput(
                    userId,
                    null,
                    true,
                    input.correlationId(),
                    input.ipAddress()
            ));
        } catch (RuntimeException ignored) {
            // Le profil est annulé au repli de la transaction si la compensation échoue.
        }
    }
}
