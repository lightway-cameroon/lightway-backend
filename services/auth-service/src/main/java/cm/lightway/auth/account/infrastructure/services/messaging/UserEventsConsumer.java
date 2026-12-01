package cm.lightway.auth.account.infrastructure.services.messaging;

import cm.lightway.auth.account.application.usecases.commands.deletecredential.DeleteCredential;
import cm.lightway.auth.account.application.usecases.commands.deletecredential.DeleteCredentialInput;
import cm.lightway.auth.account.application.usecases.commands.syncaccountstatus.SyncAccountStatus;
import cm.lightway.auth.account.application.usecases.commands.syncaccountstatus.SyncAccountStatusInput;
import cm.lightway.auth.account.domain.enums.AccountStatus;
import cm.lightway.auth.shared.infrastructure.configuration.RabbitConfig;
import cm.lightway.auth.shared.infrastructure.messaging.IntegrationEnvelope;
import cm.lightway.auth.shared.infrastructure.messaging.ProcessedEventJpaRepository;
import cm.lightway.auth.shared.infrastructure.messaging.ProcessedEventPersistenceModel;
import cm.lightway.auth.shared.infrastructure.web.CorrelationIdFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.Map;
import java.util.UUID;

@Component
public class UserEventsConsumer {

    private static final Logger log = LoggerFactory.getLogger(UserEventsConsumer.class);

    private final SyncAccountStatus syncAccountStatus;
    private final DeleteCredential deleteCredential;
    private final ProcessedEventJpaRepository processedEvents;
    private final Clock clock;

    public UserEventsConsumer(
            SyncAccountStatus syncAccountStatus,
            DeleteCredential deleteCredential,
            ProcessedEventJpaRepository processedEvents,
            Clock clock
    ) {
        this.syncAccountStatus = syncAccountStatus;
        this.deleteCredential = deleteCredential;
        this.processedEvents = processedEvents;
        this.clock = clock;
    }

    @RabbitListener(queues = RabbitConfig.USER_EVENTS_QUEUE)
    @Transactional
    public void onMessage(IntegrationEnvelope envelope) {
        if (envelope == null || envelope.eventId() == null || envelope.type() == null) {
            throw new AmqpRejectAndDontRequeueException("Enveloppe d'événement invalide");
        }
        if (processedEvents.existsById(envelope.eventId())) {
            return;
        }
        if (envelope.correlationId() != null) {
            MDC.put(CorrelationIdFilter.ATTRIBUTE, envelope.correlationId());
        }
        try {
            Map<String, Object> data = envelope.data() == null ? Map.of() : envelope.data();
            switch (envelope.type()) {
                case "user.status-changed" -> handleStatusChanged(envelope, data);
                case "user.deleted" -> handleUserDeleted(envelope, data);
                default -> log.debug("Événement utilisateur ignoré : {}", envelope.type());
            }
            processedEvents.save(new ProcessedEventPersistenceModel(envelope.eventId(), clock.instant()));
        } catch (IllegalArgumentException exception) {
            throw new AmqpRejectAndDontRequeueException("Données d'événement utilisateur invalides", exception);
        } finally {
            MDC.remove(CorrelationIdFilter.ATTRIBUTE);
        }
    }

    private void handleStatusChanged(IntegrationEnvelope envelope, Map<String, Object> data) {
        UUID userId = requireUuid(data.get("userId"), "userId");
        String statusText = requireText(data.get("newStatus"), "newStatus");
        AccountStatus newStatus = AccountStatus.valueOf(statusText);
        syncAccountStatus.execute(new SyncAccountStatusInput(userId, newStatus, envelope.occurredAt()));
    }

    private void handleUserDeleted(IntegrationEnvelope envelope, Map<String, Object> data) {
        UUID userId = requireUuid(data.get("userId"), "userId");
        deleteCredential.execute(new DeleteCredentialInput(userId, envelope.occurredAt()));
    }

    private static UUID requireUuid(Object raw, String field) {
        return UUID.fromString(requireText(raw, field));
    }

    private static String requireText(Object raw, String field) {
        if (raw == null) {
            throw new IllegalArgumentException(field + " manquant");
        }
        String text = raw.toString().trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException(field + " vide");
        }
        return text;
    }
}
