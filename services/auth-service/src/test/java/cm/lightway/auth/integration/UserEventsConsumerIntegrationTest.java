package cm.lightway.auth.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cm.lightway.auth.shared.infrastructure.messaging.IntegrationEnvelope;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

class UserEventsConsumerIntegrationTest extends IntegrationTestBase {

    private static final String EXCHANGE = "lightway.events";

    @Autowired
    RabbitTemplate rabbit;

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void statusChangedSuspendLeCompteEtEstIdempotent() {
        UUID userId = insertCredential();
        IntegrationEnvelope envelope = envelope("user.status-changed",
                Map.of("userId", userId.toString(), "oldStatus", "ACTIF", "newStatus", "SUSPENDU",
                        "actorId", UUID.randomUUID().toString()));

        rabbit.convertAndSend(EXCHANGE, "user.status-changed", envelope);
        assertTrue(eventually(20, () -> "SUSPENDU".equals(statusOf(userId))), "le statut aurait dû passer à SUSPENDU");

        // même événement rejoué : traité une seule fois
        rabbit.convertAndSend(EXCHANGE, "user.status-changed", envelope);
        UUID marker = insertCredential();
        rabbit.convertAndSend(EXCHANGE, "user.status-changed", envelope("user.status-changed",
                Map.of("userId", marker.toString(), "oldStatus", "ACTIF", "newStatus", "SUSPENDU",
                        "actorId", UUID.randomUUID().toString())));
        assertTrue(eventually(20, () -> "SUSPENDU".equals(statusOf(marker))), "file bloquée après le rejeu");
        assertEquals(1, jdbc.queryForObject(
                "select count(*) from processed_events where event_id = ?", Integer.class, envelope.eventId()));
    }

    @Test
    void userDeletedSupprimeLesIdentifiants() {
        UUID userId = insertCredential();
        rabbit.convertAndSend(EXCHANGE, "user.deleted", envelope("user.deleted",
                Map.of("userId", userId.toString(), "cause", "ADMIN")));
        assertTrue(eventually(20, () -> countCredential(userId) == 0), "les identifiants auraient dû être supprimés");
    }

    @Test
    void unEvenementInvalideVaDansLaFileDesMessagesMorts() {
        rabbit.convertAndSend(EXCHANGE, "user.status-changed", envelope("user.status-changed", Map.of()));
        Message dead = null;
        for (int i = 0; i < 6 && dead == null; i++) {
            dead = rabbit.receive("auth.user-events.dlq", 5000);
        }
        assertNotNull(dead, "aucun message dans auth.user-events.dlq");
    }

    // helpers

    private IntegrationEnvelope envelope(String type, Map<String, Object> data) {
        return new IntegrationEnvelope(UUID.randomUUID(), type, 1, Instant.now(), "corr-test", "utilisateurs-service", data);
    }

    private UUID insertCredential() {
        UUID id = UUID.randomUUID();
        Instant old = Instant.now().minus(1, ChronoUnit.HOURS); // plus ancien que l'événement : il sera appliqué
        jdbc.update("""
                insert into credentials (user_id, email, password_hash, role, status, failed_attempts, created_at, updated_at)
                values (?, ?, 'x', 'CONDUCTEUR', 'ACTIF', 0, ?, ?)
                """, id, id + "@test.cm", java.sql.Timestamp.from(old), java.sql.Timestamp.from(old));
        return id;
    }

    private String statusOf(UUID id) {
        return jdbc.queryForObject("select status from credentials where user_id = ?", String.class, id);
    }

    private int countCredential(UUID id) {
        return jdbc.queryForObject("select count(*) from credentials where user_id = ?", Integer.class, id);
    }
}
