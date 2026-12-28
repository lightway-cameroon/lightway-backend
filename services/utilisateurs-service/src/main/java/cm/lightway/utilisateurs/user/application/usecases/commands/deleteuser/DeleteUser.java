package cm.lightway.utilisateurs.user.application.usecases.commands.deleteuser;

import cm.lightway.utilisateurs.shared.application.DomainEventPublisher;
import cm.lightway.utilisateurs.user.application.ActiveAdministrator;
import cm.lightway.utilisateurs.user.application.UserDetails;
import cm.lightway.utilisateurs.user.domain.entities.User;
import cm.lightway.utilisateurs.user.domain.enums.AccountStatus;
import cm.lightway.utilisateurs.user.domain.events.UserEvents.UserDeleted;
import cm.lightway.utilisateurs.user.domain.exceptions.UserNotFoundException;
import cm.lightway.utilisateurs.user.domain.repositories.ProfilePhotoRepository;
import cm.lightway.utilisateurs.user.domain.repositories.UserRepository;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

public final class DeleteUser {

    public static final String CAUSE_ADMIN = "ADMIN";
    public static final String CAUSE_COMPENSATION = "REGISTRATION_COMPENSATION";

    private final UserRepository users;
    private final ProfilePhotoRepository photos;
    private final DomainEventPublisher events;
    private final Clock clock;

    public DeleteUser(UserRepository users, ProfilePhotoRepository photos, DomainEventPublisher events, Clock clock) {
        this.users = users;
        this.photos = photos;
        this.events = events;
        this.clock = clock;
    }

    public DeleteUserOutput execute(DeleteUserInput input) {
        User actor = null;
        if (!input.compensation()) {
            actor = ActiveAdministrator.require(users, input.actorId());
        }
        var found = users.findById(input.userId());
        if (found.isEmpty()) {
            if (input.compensation()) {
                return new DeleteUserOutput(false, null);
            }
            throw new UserNotFoundException(input.userId());
        }
        User user = found.get();
        if (input.compensation() && user.status() == AccountStatus.SUPPRIME) {
            return new DeleteUserOutput(false, UserDetails.from(user));
        }
        Instant now = clock.instant();
        user.anonymize(actor == null ? null : actor.id(), input.compensation(), now);
        photos.deleteByUserId(user.id());
        users.save(user);
        events.publish(new UserDeleted(
                UUID.randomUUID(),
                now,
                input.correlationId(),
                input.ipAddress(),
                user.id(),
                actor == null ? null : actor.id(),
                actor == null ? null : actor.role().name(),
                input.compensation() ? CAUSE_COMPENSATION : CAUSE_ADMIN
        ));
        return new DeleteUserOutput(true, UserDetails.from(user));
    }
}
