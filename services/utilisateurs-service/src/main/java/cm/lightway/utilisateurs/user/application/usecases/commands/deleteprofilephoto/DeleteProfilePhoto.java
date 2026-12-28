package cm.lightway.utilisateurs.user.application.usecases.commands.deleteprofilephoto;

import cm.lightway.utilisateurs.shared.application.DomainEventPublisher;
import cm.lightway.utilisateurs.user.application.UserDetails;
import cm.lightway.utilisateurs.user.domain.entities.User;
import cm.lightway.utilisateurs.user.domain.events.UserEvents.UserProfileUpdated;
import cm.lightway.utilisateurs.user.domain.exceptions.UserNotFoundException;
import cm.lightway.utilisateurs.user.domain.repositories.ProfilePhotoRepository;
import cm.lightway.utilisateurs.user.domain.repositories.UserRepository;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class DeleteProfilePhoto {

    private final UserRepository users;
    private final ProfilePhotoRepository photos;
    private final DomainEventPublisher events;
    private final Clock clock;

    public DeleteProfilePhoto(
            UserRepository users,
            ProfilePhotoRepository photos,
            DomainEventPublisher events,
            Clock clock
    ) {
        this.users = users;
        this.photos = photos;
        this.events = events;
        this.clock = clock;
    }

    public DeleteProfilePhotoOutput execute(DeleteProfilePhotoInput input) {
        User user = users.findById(input.userId()).orElseThrow(() -> new UserNotFoundException(input.userId()));
        Instant now = clock.instant();
        if (user.clearPhoto(now)) {
            photos.deleteByUserId(user.id());
            users.save(user);
            events.publish(new UserProfileUpdated(
                    UUID.randomUUID(),
                    now,
                    input.correlationId(),
                    input.ipAddress(),
                    user.id(),
                    user.id(),
                    user.role().name(),
                    List.of("photo")
            ));
        }
        return new DeleteProfilePhotoOutput(UserDetails.from(user));
    }
}
