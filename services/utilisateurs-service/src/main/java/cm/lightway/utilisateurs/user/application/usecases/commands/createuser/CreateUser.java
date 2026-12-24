package cm.lightway.utilisateurs.user.application.usecases.commands.createuser;

import cm.lightway.utilisateurs.shared.application.DomainEventPublisher;
import cm.lightway.utilisateurs.user.application.UserDetails;
import cm.lightway.utilisateurs.user.domain.entities.User;
import cm.lightway.utilisateurs.user.domain.enums.Role;
import cm.lightway.utilisateurs.user.domain.events.UserEvents.UserCreated;
import cm.lightway.utilisateurs.user.domain.exceptions.EmailAlreadyUsedException;
import cm.lightway.utilisateurs.user.domain.repositories.UserRepository;
import cm.lightway.utilisateurs.user.domain.valueobjects.Email;
import cm.lightway.utilisateurs.user.domain.valueobjects.PersonName;
import cm.lightway.utilisateurs.user.domain.valueobjects.PhoneNumber;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

public final class CreateUser {

    private final UserRepository users;
    private final DomainEventPublisher events;
    private final Clock clock;

    public CreateUser(UserRepository users, DomainEventPublisher events, Clock clock) {
        this.users = users;
        this.events = events;
        this.clock = clock;
    }

    public CreateUserOutput execute(CreateUserInput input) {
        Email email = new Email(input.email());
        if (users.findByEmail(email).isPresent()) {
            throw new EmailAlreadyUsedException();
        }
        Role role = input.role() == null ? Role.CONDUCTEUR : input.role();
        Instant now = clock.instant();
        User user = User.create(
                UUID.randomUUID(),
                email,
                new PersonName(input.name()),
                PhoneNumber.optional(input.phone()),
                role,
                now
        );
        users.save(user);
        events.publish(new UserCreated(
                UUID.randomUUID(),
                now,
                input.correlationId(),
                input.ipAddress(),
                user.id(),
                user.email().value(),
                user.name().value(),
                user.role().name(),
                user.status().name()
        ));
        return new CreateUserOutput(UserDetails.from(user));
    }
}
