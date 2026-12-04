package cm.lightway.utilisateurs.audit.infrastructure.configuration;

import cm.lightway.utilisateurs.audit.application.usecases.commands.recordauditentry.RecordAuditEntry;
import cm.lightway.utilisateurs.audit.application.usecases.queries.listauditentries.ListAuditEntries;
import cm.lightway.utilisateurs.audit.domain.repositories.AuditRepository;
import cm.lightway.utilisateurs.audit.domain.repositories.ProcessedEventStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class AuditModuleConfiguration {

    @Bean
    RecordAuditEntry recordAuditEntry(AuditRepository entries, ProcessedEventStore processedEvents, Clock clock) {
        return new RecordAuditEntry(entries, processedEvents, clock);
    }

    @Bean
    ListAuditEntries listAuditEntries(AuditRepository entries) {
        return new ListAuditEntries(entries);
    }
}
