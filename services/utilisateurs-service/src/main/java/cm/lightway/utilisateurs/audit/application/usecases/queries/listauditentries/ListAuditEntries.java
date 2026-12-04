package cm.lightway.utilisateurs.audit.application.usecases.queries.listauditentries;

import cm.lightway.utilisateurs.audit.application.AuditEntryDetails;
import cm.lightway.utilisateurs.audit.domain.repositories.AuditRepository;
import cm.lightway.utilisateurs.audit.domain.repositories.AuditSearchCriteria;
import cm.lightway.utilisateurs.shared.domain.PageQuery;
import cm.lightway.utilisateurs.shared.domain.PageResult;

public final class ListAuditEntries {

    private final AuditRepository entries;

    public ListAuditEntries(AuditRepository entries) {
        this.entries = entries;
    }

    public ListAuditEntriesOutput execute(ListAuditEntriesInput input) {
        var found = entries.search(new AuditSearchCriteria(
                blankToNull(input.action()),
                blankToNull(input.targetType()),
                input.from(),
                input.to(),
                new PageQuery(input.page(), input.size())
        ));
        PageResult<AuditEntryDetails> page = new PageResult<>(
                found.items().stream()
                        .map(entry -> new AuditEntryDetails(
                                entry.id(),
                                entry.actorId(),
                                entry.actorRole(),
                                entry.action(),
                                entry.targetType(),
                                entry.targetId(),
                                entry.details(),
                                entry.ipAddress(),
                                entry.occurredAt()
                        ))
                        .toList(),
                found.page(),
                found.size(),
                found.totalElements()
        );
        return new ListAuditEntriesOutput(page);
    }

    private static String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
