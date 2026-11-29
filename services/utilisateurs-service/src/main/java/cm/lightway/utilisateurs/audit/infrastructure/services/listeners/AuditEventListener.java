package cm.lightway.utilisateurs.audit.infrastructure.services.listeners;

import cm.lightway.utilisateurs.audit.application.AuditActions;
import cm.lightway.utilisateurs.audit.application.usecases.commands.recordauditentry.RecordAuditEntry;
import cm.lightway.utilisateurs.audit.application.usecases.commands.recordauditentry.RecordAuditEntryInput;
import cm.lightway.utilisateurs.consent.domain.events.ConsentChanged;
import cm.lightway.utilisateurs.shared.domain.DomainEvent;
import cm.lightway.utilisateurs.user.domain.events.UserEvents.UserCreated;
import cm.lightway.utilisateurs.user.domain.events.UserEvents.UserDeleted;
import cm.lightway.utilisateurs.user.domain.events.UserEvents.UserProfileUpdated;
import cm.lightway.utilisateurs.user.domain.events.UserEvents.UserReactivated;
import cm.lightway.utilisateurs.user.domain.events.UserEvents.UserSuspended;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Component
public class AuditEventListener {

    private final RecordAuditEntry recordAuditEntry;
    private final ObjectMapper objectMapper;

    public AuditEventListener(RecordAuditEntry recordAuditEntry, ObjectMapper objectMapper) {
        this.recordAuditEntry = recordAuditEntry;
        this.objectMapper = objectMapper;
    }

    @EventListener
    public void onUserCreated(UserCreated event) {
        record(event, event.userId(), event.role(), AuditActions.USER_CREATED, AuditActions.TARGET_USER,
                event.userId().toString(), mapOf("role", event.role(), "correlationId", event.correlationId()));
    }

    @EventListener
    public void onProfileUpdated(UserProfileUpdated event) {
        record(event, event.actorId(), event.actorRole(), AuditActions.USER_PROFILE_UPDATED, AuditActions.TARGET_USER,
                event.userId().toString(), mapOf("fields", event.fields(), "correlationId", event.correlationId()));
    }

    @EventListener
    public void onSuspended(UserSuspended event) {
        record(event, event.actorId(), event.actorRole(), AuditActions.USER_SUSPENDED, AuditActions.TARGET_USER,
                event.userId().toString(), mapOf(
                        "reason", event.reason(),
                        "previousStatus", event.oldStatus(),
                        "correlationId", event.correlationId()
                ));
    }

    @EventListener
    public void onReactivated(UserReactivated event) {
        record(event, event.actorId(), event.actorRole(), AuditActions.USER_REACTIVATED, AuditActions.TARGET_USER,
                event.userId().toString(), mapOf(
                        "previousStatus", event.oldStatus(),
                        "correlationId", event.correlationId()
                ));
    }

    @EventListener
    public void onDeleted(UserDeleted event) {
        record(event, event.actorId(), event.actorRole(), AuditActions.USER_DELETED, AuditActions.TARGET_USER,
                event.userId().toString(), mapOf("cause", event.cause(), "correlationId", event.correlationId()));
    }

    @EventListener
    public void onConsentChanged(ConsentChanged event) {
        record(event, event.userId(), "CONDUCTEUR", AuditActions.CONSENT_CHANGED, AuditActions.TARGET_CONSENT,
                event.consentId().toString(), mapOf(
                        "purpose", event.purpose(),
                        "accepted", event.accepted(),
                        "textVersion", event.textVersion(),
                        "correlationId", event.correlationId()
                ));
    }

    private void record(
            DomainEvent event,
            UUID actorId,
            String actorRole,
            String action,
            String targetType,
            String targetId,
            Map<String, Object> details
    ) {
        recordAuditEntry.execute(new RecordAuditEntryInput(
                event.eventId(),
                actorId,
                actorRole,
                action,
                targetType,
                targetId,
                write(details),
                event.ipAddress(),
                event.occurredAt()
        ));
    }

    private String write(Map<String, Object> details) {
        try {
            return objectMapper.writeValueAsString(details);
        } catch (Exception exception) {
            throw new IllegalStateException("Impossible de sérialiser les détails d'audit", exception);
        }
    }

    private static Map<String, Object> mapOf(Object... pairs) {
        Map<String, Object> values = new LinkedHashMap<>();
        for (int index = 0; index < pairs.length; index += 2) {
            values.put((String) pairs[index], pairs[index + 1]);
        }
        return values;
    }
}
