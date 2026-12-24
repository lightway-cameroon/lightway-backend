package cm.lightway.notification.mail.infrastructure.services.messaging;

import cm.lightway.notification.mail.application.gateways.ProcessedEventStore;
import cm.lightway.notification.shared.infrastructure.configuration.NotificationProperties;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Stockage en mémoire borné pour l'idempotence des événements RabbitMQ.
 * Peut être remplacé par un adaptateur persistant (PostgreSQL/Redis) si la
 * déduplication doit survivre aux redémarrages du service.
 */
@Component
public class InMemoryProcessedEventStore implements ProcessedEventStore {

    private final Set<UUID> processedEventIds;

    public InMemoryProcessedEventStore(NotificationProperties properties) {
        int maxSize = (properties.rabbit() != null && properties.rabbit().processedEventsMaxSize() > 0)
                ? properties.rabbit().processedEventsMaxSize()
                : 10_000;
        this.processedEventIds = Collections.synchronizedSet(
                Collections.newSetFromMap(new LinkedHashMap<>(16, 0.75f, false) {
                    @Override
                    protected boolean removeEldestEntry(Map.Entry<UUID, Boolean> eldest) {
                        return size() > maxSize;
                    }
                })
        );
    }

    @Override
    public boolean markIfNew(UUID eventId) {
        return processedEventIds.add(eventId);
    }

    @Override
    public void unmark(UUID eventId) {
        processedEventIds.remove(eventId);
    }
}
