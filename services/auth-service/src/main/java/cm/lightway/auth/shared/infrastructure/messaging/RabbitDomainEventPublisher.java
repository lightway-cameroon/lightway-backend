package cm.lightway.auth.shared.infrastructure.messaging;

import cm.lightway.auth.shared.domain.DomainEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class RabbitDomainEventPublisher {

    public static final String PRODUCER = "auth-service";

    private static final Logger log = LoggerFactory.getLogger(RabbitDomainEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;

    public RabbitDomainEventPublisher(
            RabbitTemplate rabbitTemplate,
            @Value("${app.rabbit.exchange}") String exchange
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void publish(DomainEvent event) {
        if (!event.type().startsWith("auth.")) {
            return;
        }
        IntegrationEnvelope envelope = new IntegrationEnvelope(
                event.eventId(),
                event.type(),
                event.version(),
                event.occurredAt(),
                event.correlationId(),
                PRODUCER,
                event.integrationData()
        );
        try {
            rabbitTemplate.convertAndSend(exchange, event.type(), envelope);
        } catch (RuntimeException exception) {
            log.error("Publication impossible pour {} {}", event.type(), event.eventId(), exception);
        }
    }
}
