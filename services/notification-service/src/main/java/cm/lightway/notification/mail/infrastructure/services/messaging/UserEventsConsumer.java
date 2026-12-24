package cm.lightway.notification.mail.infrastructure.services.messaging;

import cm.lightway.notification.mail.application.gateways.ProcessedEventStore;
import cm.lightway.notification.mail.application.usecases.commands.sendwelcomeemail.SendWelcomeEmail;
import cm.lightway.notification.mail.application.usecases.commands.sendwelcomeemail.SendWelcomeEmailInput;
import cm.lightway.notification.shared.domain.exception.DomainValidationException;
import cm.lightway.notification.shared.infrastructure.configuration.RabbitConfig;
import cm.lightway.notification.shared.infrastructure.messaging.IntegrationEnvelope;
import cm.lightway.notification.shared.infrastructure.web.CorrelationIdFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class UserEventsConsumer {

    private static final Logger log = LoggerFactory.getLogger(UserEventsConsumer.class);

    private final SendWelcomeEmail sendWelcomeEmail;
    private final ProcessedEventStore processedEventStore;

    public UserEventsConsumer(SendWelcomeEmail sendWelcomeEmail, ProcessedEventStore processedEventStore) {
        this.sendWelcomeEmail = sendWelcomeEmail;
        this.processedEventStore = processedEventStore;
    }

    @RabbitListener(queues = "${app.rabbit.user-events-queue:" + RabbitConfig.USER_EVENTS_QUEUE + "}")
    public void onMessage(IntegrationEnvelope envelope) {
        if (envelope == null || envelope.eventId() == null || envelope.type() == null) {
            throw new AmqpRejectAndDontRequeueException("Enveloppe d'événement invalide");
        }
        if (!processedEventStore.markIfNew(envelope.eventId())) {
            log.debug("Événement {} déjà traité, ignoré", envelope.eventId());
            return;
        }
        if (envelope.correlationId() != null) {
            MDC.put(CorrelationIdFilter.ATTRIBUTE, envelope.correlationId());
        }
        try {
            if (!RabbitConfig.USER_CREATED_ROUTING_KEY.equals(envelope.type())) {
                log.debug("Événement utilisateur ignoré : {}", envelope.type());
                return;
            }
            Map<String, Object> data = envelope.data() == null ? Map.of() : envelope.data();
            handleUserCreated(data);
        } catch (IllegalArgumentException | DomainValidationException exception) {
            processedEventStore.unmark(envelope.eventId());
            throw new AmqpRejectAndDontRequeueException("Données d'événement user.created invalides", exception);
        } catch (RuntimeException exception) {
            processedEventStore.unmark(envelope.eventId());
            throw exception;
        } finally {
            MDC.remove(CorrelationIdFilter.ATTRIBUTE);
        }
    }

    private void handleUserCreated(Map<String, Object> data) {
        UUID userId = requireUuid(data.get("userId"), "userId");
        String email = requireText(data.get("email"), "email");
        String role = requireText(data.get("role"), "role");
        String status = requireText(data.get("status"), "status");
        String name = optionalText(data.get("name"));

        var result = sendWelcomeEmail.execute(new SendWelcomeEmailInput(userId, email, name, role, status));
        if (result.isEmpty()) {
            log.info("E-mail de bienvenue ignoré pour l'utilisateur {} (statut={})", userId, status);
        }
    }

    private static UUID requireUuid(Object raw, String field) {
        return UUID.fromString(requireText(raw, field));
    }

    private static String requireText(Object raw, String field) {
        String text = optionalText(raw);
        if (text == null) {
            throw new IllegalArgumentException(field + " manquant ou vide");
        }
        return text;
    }

    private static String optionalText(Object raw) {
        if (raw == null) {
            return null;
        }
        String text = raw.toString().trim();
        return text.isEmpty() ? null : text;
    }
}
