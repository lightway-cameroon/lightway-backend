package cm.lightway.auth.contract;

import cm.lightway.auth.passwordreset.domain.events.PasswordChanged;
import cm.lightway.auth.passwordreset.domain.events.PasswordResetRequested;
import cm.lightway.auth.session.domain.events.LoginFailed;
import cm.lightway.auth.session.domain.events.LoginSucceeded;
import cm.lightway.auth.shared.domain.DomainEvent;
import cm.lightway.auth.shared.infrastructure.messaging.IntegrationEnvelope;
import cm.lightway.auth.shared.infrastructure.messaging.RabbitDomainEventPublisher;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class AuthEventsContractTest {

    private static final String HASH = "a".repeat(64);

    @Test
    void loginSucceeded() {
        check(new LoginSucceeded(UUID.randomUUID(), Instant.now(), "corr-1", "10.0.0.1", UUID.randomUUID(), "CONDUCTEUR"));
    }

    @Test
    void loginFailed() {
        check(new LoginFailed(UUID.randomUUID(), Instant.now(), "corr-1", "10.0.0.1", HASH));
    }

    @Test
    void passwordResetRequested() {
        check(new PasswordResetRequested(UUID.randomUUID(), Instant.now(), "corr-1", "10.0.0.1", UUID.randomUUID(), HASH));
    }

    @Test
    void passwordChanged() {
        check(new PasswordChanged(UUID.randomUUID(), Instant.now(), "corr-1", "10.0.0.1", UUID.randomUUID(), HASH));
    }

    private static void check(DomainEvent event) {
        IntegrationEnvelope envelope = new IntegrationEnvelope(
                event.eventId(), event.type(), event.version(), event.occurredAt(),
                event.correlationId(), RabbitDomainEventPublisher.PRODUCER, event.integrationData());
        EventContract.assertConforms(event.type(), envelope);
    }
}
