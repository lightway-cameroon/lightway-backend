package cm.lightway.utilisateurs.audit.infrastructure.api.controllers;

import cm.lightway.utilisateurs.audit.application.usecases.queries.listauditentries.ListAuditEntries;
import cm.lightway.utilisateurs.audit.application.usecases.queries.listauditentries.ListAuditEntriesInput;
import cm.lightway.utilisateurs.audit.infrastructure.api.responses.AuditEntryResponse;
import cm.lightway.utilisateurs.shared.infrastructure.api.PageResponse;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/admin/audit-logs")
@Validated
public class AuditLogController {

    private final ListAuditEntries listAuditEntries;

    public AuditLogController(ListAuditEntries listAuditEntries) {
        this.listAuditEntries = listAuditEntries;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public PageResponse<AuditEntryResponse> list(
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String targetType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        var result = listAuditEntries.execute(new ListAuditEntriesInput(action, targetType, from, to, page, size)).page();
        return PageResponse.of(result, result.items().stream().map(AuditEntryResponse::from).toList());
    }
}
