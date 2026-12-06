package cm.lightway.utilisateurs.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cm.lightway.utilisateurs.shared.infrastructure.messaging.IntegrationEnvelope;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

class AuthEventsConsumerIntegrationTest extends IntegrationTestBase {

    private static final String EXCHANGE = "lightway.events";

    @Autowired
    RabbitTemplate rabbit;

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void loginReussiEstAuditeUneSeuleFois() {
        UUID userId = UUID.randomUUID();
        IntegrationEnvelope envelope = envelope("auth.login-succeeded",
                Map.of("userId", userId.toString(), "role", "CONDUCTEUR", "ipAddress", "10.0.0.7"));

        rabbit.convertAndSend(EXCHANGE, "auth.login-succeeded", envelope);
        assertTrue(eventually(20, () -> auditCount(userId) == 1), "l'entrée d'audit aurait dû être créée");

        rabbit.convertAndSend(EXCHANGE, "auth.login-succeeded", envelope); // rejeu
        UUID marker = UUID.randomUUID();
        rabbit.convertAndSend(EXCHANGE, "auth.login-succeeded", envelope("auth.login-succeeded",
                Map.of("userId", marker.toString(), "role", "CONDUCTEUR")));
        assertTrue(eventually(20, () -> auditCount(marker) == 1), "file bloquée après le rejeu");
        assertEquals(1, auditCount(userId), "le rejeu ne doit pas créer de doublon");
    }

    @Test
    void echecDeConnexionEstAuditeSansDonneePersonnelle() {
        String hash = "b".repeat(64);
        IntegrationEnvelope envelope = envelope("auth.login-failed", Map.of("emailHash", hash, "ipAddress", "10.0.0.8"));
        rabbit.convertAndSend(EXCHANGE, "auth.login-failed", envelope);
        assertTrue(eventually(20, () -> jdbc.queryForObject(
                "select count(*) from audit_logs where action = 'AUTH_LOGIN_FAILED' and details like ?",
                Integer.class, "%" + hash + "%") == 1), "échec de connexion non audité");
    }

    @Test
    void unEvenementInvalideVaDansLaFileDesMessagesMorts() {
        // auth.login-succeeded sans userId : rejeté sans remise en file
        rabbit.convertAndSend(EXCHANGE, "auth.login-succeeded", envelope("auth.login-succeeded", Map.of()));
        Message dead = null;
        for (int i = 0; i < 6 && dead == null; i++) {
            dead = rabbit.receive("utilisateurs.auth-events.dlq", 5000);
        }
        assertNotNull(dead, "aucun message dans utilisateurs.auth-events.dlq");
    }

    // helpers

    private IntegrationEnvelope envelope(String type, Map<String, Object> data) {
        return new IntegrationEnvelope(UUID.randomUUID(), type, 1, Instant.now(), "corr-test", "auth-service", data);
    }

    private int auditCount(UUID userId) {
        return jdbc.queryForObject(
                "select count(*) from audit_logs where action = 'AUTH_LOGIN_SUCCEEDED' and target_id = ?",
                Integer.class, userId.toString());
    }
}
