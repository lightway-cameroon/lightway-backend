package cm.lightway.utilisateurs.user.infrastructure.configuration;

import cm.lightway.utilisateurs.shared.application.DomainEventPublisher;
import cm.lightway.utilisateurs.user.application.usecases.commands.createuser.CreateUser;
import cm.lightway.utilisateurs.user.application.usecases.commands.deleteprofilephoto.DeleteProfilePhoto;
import cm.lightway.utilisateurs.user.application.usecases.commands.deleteuser.DeleteUser;
import cm.lightway.utilisateurs.user.application.usecases.commands.reactivateuser.ReactivateUser;
import cm.lightway.utilisateurs.user.application.usecases.commands.suspenduser.SuspendUser;
import cm.lightway.utilisateurs.user.application.usecases.commands.updateprofile.UpdateProfile;
import cm.lightway.utilisateurs.user.application.usecases.commands.uploadprofilephoto.UploadProfilePhoto;
import cm.lightway.utilisateurs.user.application.usecases.queries.getprofile.GetProfile;
import cm.lightway.utilisateurs.user.application.usecases.queries.getprofilephoto.GetProfilePhoto;
import cm.lightway.utilisateurs.user.application.usecases.queries.getuserbyid.GetUserById;
import cm.lightway.utilisateurs.user.application.usecases.queries.listusers.ListUsers;
import cm.lightway.utilisateurs.user.domain.repositories.ProfilePhotoRepository;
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
    DeleteUser deleteUser(UserRepository users, ProfilePhotoRepository photos, DomainEventPublisher events, Clock clock) {
        return new DeleteUser(users, photos, events, clock);
    }

    @Bean
    UploadProfilePhoto uploadProfilePhoto(
            UserRepository users,
            ProfilePhotoRepository photos,
            DomainEventPublisher events,
            Clock clock
    ) {
        return new UploadProfilePhoto(users, photos, events, clock);
    }

    @Bean
    DeleteProfilePhoto deleteProfilePhoto(
            UserRepository users,
            ProfilePhotoRepository photos,
            DomainEventPublisher events,
            Clock clock
    ) {
        return new DeleteProfilePhoto(users, photos, events, clock);
    }

    @Bean
    GetProfilePhoto getProfilePhoto(UserRepository users, ProfilePhotoRepository photos) {
        return new GetProfilePhoto(users, photos);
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
}
