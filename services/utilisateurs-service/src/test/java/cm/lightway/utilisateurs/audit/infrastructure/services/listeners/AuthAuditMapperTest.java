package cm.lightway.utilisateurs.audit.infrastructure.services.listeners;

import cm.lightway.utilisateurs.shared.infrastructure.messaging.IntegrationEnvelope;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

class AuthAuditMapperTest {

    @Test
    void hashesAPlainEmailAndNeverKeepsIt() {
        String email = "Jean.Dupont@LightWay.cm";
        var input = AuthAuditMapper.toInput(envelope("auth.login-failed", Map.of("email", email)));

        assertNull(input.actorId());
        assertFalse(input.details().toLowerCase().contains("jean.dupont"));
        assertFalse(input.details().contains("@"));
        assertEquals(AuthAuditMapper.emailHash(Map.of("email", email)), extractHash(input.details()));
    }

    @Test
    void prefersAnAlreadyHashedEmail() {
        var input = AuthAuditMapper.toInput(envelope("auth.login-failed", Map.of(
                "email", "secret@lightway.cm",
                "emailHash", "already-hashed"
        )));

        assertEquals("already-hashed", extractHash(input.details()));
        assertFalse(input.details().contains("secret@lightway.cm"));
    }

    private static IntegrationEnvelope envelope(String type, Map<String, Object> data) {
        return new IntegrationEnvelope(
                UUID.randomUUID(),
                type,
                1,
                Instant.parse("2026-11-21T09:15:32Z"),
                "corr",
                "auth-service",
                data
        );
    }

    private static String extractHash(String details) {
        String marker = "\"emailHash\":\"";
        int start = details.indexOf(marker) + marker.length();
        return details.substring(start, details.indexOf('"', start));
    }
}
