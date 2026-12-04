package cm.lightway.utilisateurs.audit.infrastructure.services.listeners;

import cm.lightway.utilisateurs.audit.application.AuditActions;
import cm.lightway.utilisateurs.audit.application.usecases.commands.recordauditentry.RecordAuditEntryInput;
import cm.lightway.utilisateurs.shared.infrastructure.messaging.IntegrationEnvelope;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public final class AuthAuditMapper {

    private AuthAuditMapper() {
    }

    public static RecordAuditEntryInput toInput(IntegrationEnvelope envelope) {
        Map<String, Object> data = envelope.data() == null ? Map.of() : envelope.data();
        return switch (envelope.type()) {
            case "auth.login-succeeded" -> loginSucceeded(envelope, data);
            case "auth.login-failed" -> loginFailed(envelope, data);
            case "auth.password-reset-requested" -> passwordEvent(
                    envelope, data, AuditActions.AUTH_PASSWORD_RESET_REQUESTED);
            case "auth.password-changed" -> passwordEvent(
                    envelope, data, AuditActions.AUTH_PASSWORD_CHANGED);
            default -> null;
        };
    }

    private static RecordAuditEntryInput loginSucceeded(IntegrationEnvelope envelope, Map<String, Object> data) {
        String userId = text(data.get("userId"));
        if (userId == null) {
            throw new InvalidAuthEventException("userId manquant");
        }
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("correlationId", envelope.correlationId());
        String role = text(data.get("role"));
        if (role != null) {
            details.put("role", role);
        }
        return new RecordAuditEntryInput(
                envelope.eventId(),
                parseUuid(userId),
                role,
                AuditActions.AUTH_LOGIN_SUCCEEDED,
                AuditActions.TARGET_USER,
                userId,
                detailsJson(details),
                text(data.get("ipAddress")),
                envelope.occurredAt()
        );
    }

    private static RecordAuditEntryInput loginFailed(IntegrationEnvelope envelope, Map<String, Object> data) {
        String emailHash = emailHash(data);
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("correlationId", envelope.correlationId());
        if (emailHash != null) {
            details.put("emailHash", emailHash);
        }
        return new RecordAuditEntryInput(
                envelope.eventId(),
                null,
                null,
                AuditActions.AUTH_LOGIN_FAILED,
                AuditActions.TARGET_CREDENTIAL,
                null,
                detailsJson(details),
                text(data.get("ipAddress")),
                envelope.occurredAt()
        );
    }

    private static RecordAuditEntryInput passwordEvent(
            IntegrationEnvelope envelope,
            Map<String, Object> data,
            String action
    ) {
        String userId = text(data.get("userId"));
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("correlationId", envelope.correlationId());
        String emailHash = emailHash(data);
        if (emailHash != null) {
            details.put("emailHash", emailHash);
        }
        return new RecordAuditEntryInput(
                envelope.eventId(),
                userId == null ? null : parseUuid(userId),
                null,
                action,
                userId == null ? AuditActions.TARGET_CREDENTIAL : AuditActions.TARGET_USER,
                userId,
                detailsJson(details),
                text(data.get("ipAddress")),
                envelope.occurredAt()
        );
    }

    static String emailHash(Map<String, Object> data) {
        String alreadyHashed = text(data.get("emailHash"));
        if (alreadyHashed != null) {
            return alreadyHashed;
        }
        String email = text(data.get("email"));
        if (email == null) {
            return null;
        }
        return sha256(email.trim().toLowerCase(Locale.ROOT));
    }

    private static String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private static UUID parseUuid(String value) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException exception) {
            throw new InvalidAuthEventException("Identifiant invalide");
        }
    }

    private static String text(Object value) {
        if (value == null) {
            return null;
        }
        String text = value.toString().trim();
        return text.isEmpty() ? null : text;
    }

    private static String detailsJson(Map<String, Object> details) {
        StringBuilder json = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, Object> entry : details.entrySet()) {
            if (entry.getValue() == null) {
                continue;
            }
            if (!first) {
                json.append(',');
            }
            first = false;
            json.append('"').append(escape(entry.getKey())).append("\":");
            json.append('"').append(escape(entry.getValue().toString())).append('"');
        }
        json.append('}');
        return json.toString();
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
