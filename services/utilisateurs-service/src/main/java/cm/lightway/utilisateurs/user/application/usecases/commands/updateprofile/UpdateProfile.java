package cm.lightway.utilisateurs.user.application.usecases.commands.updateprofile;

import cm.lightway.utilisateurs.shared.application.DomainEventPublisher;
import cm.lightway.utilisateurs.user.application.UserDetails;
import cm.lightway.utilisateurs.user.domain.entities.User;
import cm.lightway.utilisateurs.user.domain.events.UserEvents.UserProfileUpdated;
import cm.lightway.utilisateurs.user.domain.exceptions.UserNotFoundException;
import cm.lightway.utilisateurs.user.domain.repositories.UserRepository;
import cm.lightway.utilisateurs.user.domain.valueobjects.PersonName;
import cm.lightway.utilisateurs.user.domain.valueobjects.PhoneNumber;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class UpdateProfile {

    private final UserRepository users;
    private final DomainEventPublisher events;
    private final Clock clock;

    public UpdateProfile(UserRepository users, DomainEventPublisher events, Clock clock) {
        this.users = users;
        this.events = events;
        this.clock = clock;
    }

    public UpdateProfileOutput execute(UpdateProfileInput input) {
        User user = users.findById(input.userId()).orElseThrow(() -> new UserNotFoundException(input.userId()));
        PersonName name = new PersonName(input.name());
        PhoneNumber phone = PhoneNumber.optional(input.phone());
        List<String> fields = changedFields(user, name, phone);
        Instant now = clock.instant();
        if (user.changeProfile(name, phone, now)) {
            users.save(user);
            events.publish(new UserProfileUpdated(
                    UUID.randomUUID(),
                    now,
                    input.correlationId(),
                    input.ipAddress(),
                    user.id(),
                    user.id(),
                    user.role().name(),
                    fields
            ));
        }
        return new UpdateProfileOutput(UserDetails.from(user));
    }

    private static List<String> changedFields(User user, PersonName name, PhoneNumber phone) {
        List<String> fields = new ArrayList<>();
        if (!user.name().equals(name)) {
            fields.add("name");
        }
        String currentPhone = user.phone() == null ? null : user.phone().value();
        String nextPhone = phone == null ? null : phone.value();
        if (!Objects.equals(currentPhone, nextPhone)) {
            fields.add("phone");
        }
        return List.copyOf(fields);
    }
}
