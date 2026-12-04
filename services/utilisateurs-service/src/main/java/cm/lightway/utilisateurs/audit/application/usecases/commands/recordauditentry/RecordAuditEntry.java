package cm.lightway.utilisateurs.audit.application.usecases.commands.recordauditentry;

import cm.lightway.utilisateurs.audit.domain.entities.AuditEntry;
import cm.lightway.utilisateurs.audit.domain.repositories.AuditRepository;
import cm.lightway.utilisateurs.audit.domain.repositories.ProcessedEventStore;

import java.time.Clock;
import java.util.UUID;

public final class RecordAuditEntry {

    private final AuditRepository entries;
    private final ProcessedEventStore processedEvents;
    private final Clock clock;

    public RecordAuditEntry(AuditRepository entries, ProcessedEventStore processedEvents, Clock clock) {
        this.entries = entries;
        this.processedEvents = processedEvents;
        this.clock = clock;
    }

    public boolean execute(RecordAuditEntryInput input) {
        if (!processedEvents.markIfNew(input.eventId(), clock.instant())) {
            return false;
        }
        entries.append(new AuditEntry(
                UUID.randomUUID(),
                input.actorId(),
                input.actorRole(),
                input.action(),
                input.targetType(),
                input.targetId(),
                input.details(),
                input.ipAddress(),
                input.occurredAt()
        ));
        return true;
    }
}
