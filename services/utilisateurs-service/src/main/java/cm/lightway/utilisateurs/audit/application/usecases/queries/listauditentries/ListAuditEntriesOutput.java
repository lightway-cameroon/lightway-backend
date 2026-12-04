package cm.lightway.utilisateurs.audit.application.usecases.queries.listauditentries;

import cm.lightway.utilisateurs.audit.application.AuditEntryDetails;
import cm.lightway.utilisateurs.shared.domain.PageResult;

public record ListAuditEntriesOutput(PageResult<AuditEntryDetails> page) {
}
