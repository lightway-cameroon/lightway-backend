package cm.lightway.utilisateurs.user.application.usecases.commands.uploadprofilephoto;

import cm.lightway.utilisateurs.shared.application.DomainEventPublisher;
import cm.lightway.utilisateurs.user.application.UserDetails;
import cm.lightway.utilisateurs.user.domain.entities.ProfilePhoto;
import cm.lightway.utilisateurs.user.domain.entities.User;
import cm.lightway.utilisateurs.user.domain.events.UserEvents.UserProfileUpdated;
import cm.lightway.utilisateurs.user.domain.exceptions.UserNotFoundException;
import cm.lightway.utilisateurs.user.domain.repositories.ProfilePhotoRepository;
import cm.lightway.utilisateurs.user.domain.repositories.UserRepository;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class UploadProfilePhoto {

    private final UserRepository users;
    private final ProfilePhotoRepository photos;
    private final DomainEventPublisher events;
    private final Clock clock;

    public UploadProfilePhoto(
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

    public UploadProfilePhotoOutput execute(UploadProfilePhotoInput input) {
        User user = users.findById(input.userId()).orElseThrow(() -> new UserNotFoundException(input.userId()));
        Instant now = clock.instant();
        ProfilePhoto photo = ProfilePhoto.accept(user.id(), input.content(), now);
        user.replacePhoto(photo.contentType(), now);
        photos.save(photo);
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
        return new UploadProfilePhotoOutput(UserDetails.from(user));
    }
}
