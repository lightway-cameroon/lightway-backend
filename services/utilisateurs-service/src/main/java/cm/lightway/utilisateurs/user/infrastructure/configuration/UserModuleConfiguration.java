package cm.lightway.utilisateurs.user.infrastructure.configuration;

import cm.lightway.utilisateurs.shared.application.DomainEventPublisher;
import cm.lightway.utilisateurs.user.application.gateways.AdministratorCredentialGateway;
import cm.lightway.utilisateurs.user.application.usecases.commands.assignrole.AssignRole;
import cm.lightway.utilisateurs.user.application.usecases.commands.createadministrator.CreateAdministrator;
import cm.lightway.utilisateurs.user.application.usecases.commands.createuser.CreateUser;
import cm.lightway.utilisateurs.user.application.usecases.commands.deleteuser.DeleteUser;
import cm.lightway.utilisateurs.user.application.usecases.commands.reactivateuser.ReactivateUser;
import cm.lightway.utilisateurs.user.application.usecases.commands.suspenduser.SuspendUser;
import cm.lightway.utilisateurs.user.application.usecases.commands.updateprofile.UpdateProfile;
import cm.lightway.utilisateurs.user.application.usecases.queries.getprofile.GetProfile;
import cm.lightway.utilisateurs.user.application.usecases.queries.getuserbyid.GetUserById;
import cm.lightway.utilisateurs.user.application.usecases.queries.listusers.ListUsers;
import cm.lightway.utilisateurs.user.domain.repositories.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class UserModuleConfiguration {

    @Bean
    CreateUser createUser(UserRepository users, DomainEventPublisher events, Clock clock) {
        return new CreateUser(users, events, clock);
    }

    @Bean
    UpdateProfile updateProfile(UserRepository users, DomainEventPublisher events, Clock clock) {
        return new UpdateProfile(users, events, clock);
    }

    @Bean
    SuspendUser suspendUser(UserRepository users, DomainEventPublisher events, Clock clock) {
        return new SuspendUser(users, events, clock);
    }

    @Bean
    ReactivateUser reactivateUser(UserRepository users, DomainEventPublisher events, Clock clock) {
        return new ReactivateUser(users, events, clock);
    }

    @Bean
    DeleteUser deleteUser(UserRepository users, DomainEventPublisher events, Clock clock) {
        return new DeleteUser(users, events, clock);
    }

    @Bean
    GetProfile getProfile(UserRepository users) {
        return new GetProfile(users);
    }

    @Bean
    GetUserById getUserById(UserRepository users) {
        return new GetUserById(users);
    }

    @Bean
    ListUsers listUsers(UserRepository users) {
        return new ListUsers(users);
    }

    @Bean
    CreateAdministrator createAdministrator(
            UserRepository users,
            CreateUser createUser,
            DeleteUser deleteUser,
            AdministratorCredentialGateway credentials
    ) {
        return new CreateAdministrator(users, createUser, deleteUser, credentials);
    }

    @Bean
    AssignRole assignRole(UserRepository users, Clock clock) {
        return new AssignRole(users, clock);
    }
}
