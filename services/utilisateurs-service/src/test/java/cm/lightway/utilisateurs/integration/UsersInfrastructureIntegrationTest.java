package cm.lightway.utilisateurs.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

class UsersInfrastructureIntegrationTest extends IntegrationTestBase {

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    AmqpAdmin amqpAdmin;

    @Test
    @SuppressWarnings("SqlResolve")
    void flywayAppliqueLeSchema() {
        Integer failed = jdbc.queryForObject("select count(*) from flyway_schema_history where success = false", Integer.class);
        assertEquals(0, failed);
        List<String> tables = jdbc.queryForList(
                "select table_name from information_schema.tables where table_schema = 'public'", String.class);
        for (String table : List.of("users", "user_profile_photos", "consent_subjects", "consents", "audit_logs", "processed_events")) {
            assertTrue(tables.contains(table), "table absente : " + table);
        }
    }

    @Test
    void lesFilesRabbitSontDeclarees() {
        assertNotNull(amqpAdmin.getQueueProperties("utilisateurs.auth-events"), "file utilisateurs.auth-events absente");
        assertNotNull(amqpAdmin.getQueueProperties("utilisateurs.auth-events.dlq"), "file utilisateurs.auth-events.dlq absente");
    }
}
