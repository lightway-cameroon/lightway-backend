package cm.lightway.utilisateurs.audit.application;

import cm.lightway.utilisateurs.audit.application.usecases.commands.recordauditentry.RecordAuditEntry;
import cm.lightway.utilisateurs.audit.application.usecases.commands.recordauditentry.RecordAuditEntryInput;
import cm.lightway.utilisateurs.audit.domain.entities.AuditEntry;
import cm.lightway.utilisateurs.audit.domain.repositories.AuditRepository;
import cm.lightway.utilisateurs.audit.domain.repositories.AuditSearchCriteria;
import cm.lightway.utilisateurs.audit.domain.repositories.ProcessedEventStore;
import cm.lightway.utilisateurs.shared.domain.PageResult;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecordAuditEntryTest {

    @Test
    void ignoresAnEventThatWasAlreadyRecorded() {
        InMemoryAudit audit = new InMemoryAudit();
        InMemoryProcessed processed = new InMemoryProcessed();
        RecordAuditEntry useCase = new RecordAuditEntry(
                audit, processed, Clock.fixed(Instant.parse("2026-11-21T09:15:32Z"), ZoneOffset.UTC));
        UUID eventId = UUID.randomUUID();
        RecordAuditEntryInput input = new RecordAuditEntryInput(
                eventId, null, null, AuditActions.AUTH_LOGIN_FAILED, AuditActions.TARGET_CREDENTIAL,
                null, "{\"emailHash\":\"abc\"}", "10.0.0.3", Instant.parse("2026-11-21T09:00:00Z"));

        assertTrue(useCase.execute(input));
        assertFalse(useCase.execute(input));
        assertEquals(1, audit.stored.size());
        assertNullActor(audit.stored.getFirst());
    }

    private static void assertNullActor(AuditEntry entry) {
        assertEquals(null, entry.actorId());
        assertTrue(entry.details().contains("emailHash"));
    }

    private static final class InMemoryAudit implements AuditRepository {
        private final List<AuditEntry> stored = new ArrayList<>();

        @Override
        public void append(AuditEntry entry) {
            stored.add(entry);
        }

        @Override
        public PageResult<AuditEntry> search(AuditSearchCriteria criteria) {
            return new PageResult<>(stored, 0, stored.size(), stored.size());
        }
    }

    private static final class InMemoryProcessed implements ProcessedEventStore {
        private final Set<UUID> ids = new HashSet<>();

        @Override
        public boolean markIfNew(UUID eventId, Instant processedAt) {
            return ids.add(eventId);
        }
    }
}
