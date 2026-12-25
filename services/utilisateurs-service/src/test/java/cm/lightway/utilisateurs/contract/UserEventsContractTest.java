package cm.lightway.utilisateurs.contract;

import cm.lightway.utilisateurs.consent.domain.events.ConsentChanged;
import cm.lightway.utilisateurs.shared.domain.DomainEvent;
import cm.lightway.utilisateurs.shared.infrastructure.messaging.IntegrationEnvelope;
import cm.lightway.utilisateurs.shared.infrastructure.messaging.RabbitDomainEventPublisher;
import cm.lightway.utilisateurs.user.domain.events.UserEvents;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class UserEventsContractTest {

    private static final UUID ID = UUID.randomUUID();
    private static final UUID ACTOR = UUID.randomUUID();

    @Test
    void userCreated() {
        check(new UserEvents.UserCreated(UUID.randomUUID(), Instant.now(), "corr-1", "10.0.0.1",
                ID, "a@b.cm", "Ada Nguetsa", "CONDUCTEUR", "ACTIF"));
    }

    @Test
    void userProfileUpdated() {
        check(new UserEvents.UserProfileUpdated(UUID.randomUUID(), Instant.now(), "corr-1", "10.0.0.1",
                ID, ID, "CONDUCTEUR", List.of("name", "phone", "photo")));
    }

    @Test
    void userSuspended() {
        check(new UserEvents.UserSuspended(UUID.randomUUID(), Instant.now(), "corr-1", "10.0.0.1",
                ID, "ACTIF", "SUSPENDU", ACTOR, "ADMINISTRATEUR", "abus"));
    }

    @Test
    void userDeleted() {
        check(new UserEvents.UserDeleted(UUID.randomUUID(), Instant.now(), "corr-1", "10.0.0.1",
                ID, ACTOR, "ADMINISTRATEUR", "ADMIN"));
    }

    @Test
    void consentChanged() {
        check(new ConsentChanged(UUID.randomUUID(), Instant.now(), "corr-1", "10.0.0.1",
                ID, "LOCALISATION_ARRIERE_PLAN", true, "v1", UUID.randomUUID()));
    }

    private static void check(DomainEvent event) {
        IntegrationEnvelope envelope = new IntegrationEnvelope(
                event.eventId(), event.type(), event.version(), event.occurredAt(),
                event.correlationId(), RabbitDomainEventPublisher.PRODUCER, event.integrationData());
        EventContract.assertConforms(event.type(), envelope);
    }
}
