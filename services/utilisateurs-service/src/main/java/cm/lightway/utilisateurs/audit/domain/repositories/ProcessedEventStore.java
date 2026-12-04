package cm.lightway.utilisateurs.audit.domain.repositories;

import java.time.Instant;
import java.util.UUID;

public interface ProcessedEventStore {

    /**
     * @return true si l'événement est nouveau, false s'il a déjà été traité
     */
    boolean markIfNew(UUID eventId, Instant processedAt);
}
