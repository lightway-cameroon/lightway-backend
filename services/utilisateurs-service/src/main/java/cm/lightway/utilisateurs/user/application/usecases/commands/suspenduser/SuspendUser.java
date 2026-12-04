package cm.lightway.utilisateurs.user.application.usecases.commands.suspenduser;

import cm.lightway.utilisateurs.shared.application.DomainEventPublisher;
import cm.lightway.utilisateurs.user.application.ActiveAdministrator;
import cm.lightway.utilisateurs.user.application.UserDetails;
import cm.lightway.utilisateurs.user.domain.entities.User;
import cm.lightway.utilisateurs.user.domain.enums.AccountStatus;
import cm.lightway.utilisateurs.user.domain.events.UserEvents.UserSuspended;
import cm.lightway.utilisateurs.user.domain.exceptions.UserNotFoundException;
import cm.lightway.utilisateurs.user.domain.repositories.UserRepository;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

public final class SuspendUser {

    private final UserRepository users;
    private final DomainEventPublisher events;
    private final Clock clock;

    public SuspendUser(UserRepository users, DomainEventPublisher events, Clock clock) {
        this.users = users;
        this.events = events;
        this.clock = clock;
    }

    public SuspendUserOutput execute(SuspendUserInput input) {
        User actor = ActiveAdministrator.require(users, input.actorId());
        User user = users.findById(input.userId()).orElseThrow(() -> new UserNotFoundException(input.userId()));
        Instant now = clock.instant();
        AccountStatus previous = user.suspend(input.actorId(), input.reason(), now);
        users.save(user);
        events.publish(new UserSuspended(
                UUID.randomUUID(),
                now,
                input.correlationId(),
                input.ipAddress(),
                user.id(),
                previous.name(),
                user.status().name(),
                actor.id(),
                actor.role().name(),
                user.suspensionReason()
        ));
        return new SuspendUserOutput(UserDetails.from(user));
    }
}
