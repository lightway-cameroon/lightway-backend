package cm.lightway.utilisateurs.audit.infrastructure.persistence.repositories;

import cm.lightway.utilisateurs.audit.domain.repositories.ProcessedEventStore;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.UUID;

@Repository
public class ProcessedEventStoreImpl implements ProcessedEventStore {

    private final ProcessedEventJpaRepository jpa;

    public ProcessedEventStoreImpl(ProcessedEventJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public boolean markIfNew(UUID eventId, Instant processedAt) {
        return jpa.insertIgnore(eventId, processedAt) > 0;
    }
}
