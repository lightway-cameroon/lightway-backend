package cm.lightway.auth.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

class AuthInfrastructureIntegrationTest extends IntegrationTestBase {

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
        for (String table : List.of("credentials", "refresh_tokens", "password_reset_tokens", "processed_events")) {
            assertTrue(tables.contains(table), "table absente : " + table);
        }
    }

    @Test
    void lesFilesRabbitSontDeclarees() {
        assertNotNull(amqpAdmin.getQueueProperties("auth.user-events"), "file auth.user-events absente");
        assertNotNull(amqpAdmin.getQueueProperties("auth.user-events.dlq"), "file auth.user-events.dlq absente");
    }
}
