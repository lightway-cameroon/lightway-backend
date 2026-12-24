package cm.lightway.notification.mail.infrastructure.services.messaging;

import cm.lightway.notification.mail.application.gateways.ProcessedEventStore;
import cm.lightway.notification.mail.application.usecases.commands.sendmail.SendMail;
import cm.lightway.notification.mail.application.usecases.commands.sendwelcomeemail.SendWelcomeEmail;
import cm.lightway.notification.mail.domain.entities.MailMessage;
import cm.lightway.notification.mail.domain.enums.MailDeliveryStatus;
import cm.lightway.notification.mail.domain.exceptions.MailDeliveryException;
import cm.lightway.notification.mail.domain.valueobjects.MailTemplate;
import cm.lightway.notification.shared.infrastructure.configuration.NotificationProperties;
import cm.lightway.notification.shared.infrastructure.messaging.IntegrationEnvelope;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserEventsConsumerTest {

    private List<MailMessage> sentMessages;
    private boolean failNextSend;
    private ProcessedEventStore processedEventStore;
    private UserEventsConsumer consumer;

    @BeforeEach
    void setUp() {
        sentMessages = new ArrayList<>();
        failNextSend = false;
        processedEventStore = new InMemoryProcessedEventStore(new NotificationProperties(
                "token",
                new NotificationProperties.MailProperties(false, "no-reply@lightway.cm", "LightWay", "fr"),
                new NotificationProperties.RabbitProperties("lightway.events", "notification.user-events", 100)
        ));
        SendMail sendMail = new SendMail(
                message -> {
                    if (failNextSend) {
                        failNextSend = false;
                        throw new MailDeliveryException("SMTP down");
                    }
                    sentMessages.add(message);
                    return MailDeliveryStatus.SENT;
                },
                name -> Optional.of(new MailTemplate("welcome", "Bienvenue", "Bonjour {{name}}", "<p>Bonjour {{name}}</p>")),
                Clock.fixed(Instant.parse("2026-12-21T20:00:00Z"), ZoneOffset.UTC)
        );
        consumer = new UserEventsConsumer(new SendWelcomeEmail(sendMail), processedEventStore);
    }

    @Test
    void sendsWelcomeEmailOnceForDuplicateUserCreatedEvent() {
        UUID eventId = UUID.randomUUID();
        IntegrationEnvelope envelope = new IntegrationEnvelope(
                eventId,
                "user.created",
                1,
                Instant.now(),
                "corr-1",
                "utilisateurs-service",
                Map.of(
                        "userId", UUID.randomUUID().toString(),
                        "email", "ada@lightway.cm",
                        "role", "CONDUCTEUR",
                        "status", "ACTIF",
                        "name", "Ada"
                )
        );

        consumer.onMessage(envelope);
        consumer.onMessage(envelope);

        assertEquals(1, sentMessages.size());
        assertEquals("ada@lightway.cm", sentMessages.getFirst().recipient().value());
        assertEquals("Bonjour Ada", sentMessages.getFirst().textBody());
    }

    @Test
    void unmarksEventOnTransientDeliveryFailureSoRetryCanSucceed() {
        UUID eventId = UUID.randomUUID();
        IntegrationEnvelope envelope = new IntegrationEnvelope(
                eventId,
                "user.created",
                1,
                Instant.now(),
                "corr-2",
                "utilisateurs-service",
                Map.of(
                        "userId", UUID.randomUUID().toString(),
                        "email", "bob@lightway.cm",
                        "role", "CONDUCTEUR",
                        "status", "ACTIF"
                )
        );

        failNextSend = true;
        assertThrows(MailDeliveryException.class, () -> consumer.onMessage(envelope));
        assertTrue(sentMessages.isEmpty());

        consumer.onMessage(envelope);
        assertEquals(1, sentMessages.size());
    }

    @Test
    void rejectsInvalidEnvelopeToDeadLetterQueue() {
        assertThrows(AmqpRejectAndDontRequeueException.class, () -> consumer.onMessage(null));
        assertTrue(sentMessages.isEmpty());
    }

    @Test
    void rejectsMissingRequiredFieldsToDeadLetterQueue() {
        IntegrationEnvelope envelope = new IntegrationEnvelope(
                UUID.randomUUID(),
                "user.created",
                1,
                Instant.now(),
                "corr-3",
                "utilisateurs-service",
                Map.of("userId", UUID.randomUUID().toString())
        );

        assertThrows(AmqpRejectAndDontRequeueException.class, () -> consumer.onMessage(envelope));
        assertTrue(sentMessages.isEmpty());
    }
}
