package cm.lightway.utilisateurs.audit.infrastructure.services.listeners;

import cm.lightway.utilisateurs.audit.application.usecases.commands.recordauditentry.RecordAuditEntry;
import cm.lightway.utilisateurs.audit.application.usecases.commands.recordauditentry.RecordAuditEntryInput;
import cm.lightway.utilisateurs.shared.infrastructure.configuration.RabbitConfig;
import cm.lightway.utilisateurs.shared.infrastructure.messaging.IntegrationEnvelope;
import cm.lightway.utilisateurs.shared.infrastructure.web.CorrelationIdFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AuthEventsConsumer {

    private static final Logger log = LoggerFactory.getLogger(AuthEventsConsumer.class);

    private final RecordAuditEntry recordAuditEntry;

    public AuthEventsConsumer(RecordAuditEntry recordAuditEntry) {
        this.recordAuditEntry = recordAuditEntry;
    }

    @RabbitListener(queues = RabbitConfig.AUTH_EVENTS_QUEUE)
    @Transactional
    public void onMessage(IntegrationEnvelope envelope) {
        if (envelope == null || envelope.eventId() == null || envelope.type() == null) {
            throw new AmqpRejectAndDontRequeueException("Enveloppe d'événement invalide");
        }
        if (envelope.correlationId() != null) {
            MDC.put(CorrelationIdFilter.ATTRIBUTE, envelope.correlationId());
        }
        try {
            RecordAuditEntryInput input = AuthAuditMapper.toInput(envelope);
            if (input == null) {
                log.info("Événement ignoré {}", envelope.type());
                return;
            }
            recordAuditEntry.execute(input);
        } catch (InvalidAuthEventException exception) {
            throw new AmqpRejectAndDontRequeueException(exception.getMessage(), exception);
        } finally {
            MDC.remove(CorrelationIdFilter.ATTRIBUTE);
        }
    }
}
