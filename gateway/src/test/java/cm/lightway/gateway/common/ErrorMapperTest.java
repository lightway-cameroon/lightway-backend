package cm.lightway.gateway.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ErrorMapperTest {

    private static byte[] json(String s) {
        return s.getBytes(StandardCharsets.UTF_8);
    }

    @Test
    void statutHttpVersCodeGraphQl() {
        Map<Integer, String> attendu = Map.ofEntries(
                Map.entry(400, "VALIDATION_FAILED"), Map.entry(401, "UNAUTHENTICATED"),
                Map.entry(403, "FORBIDDEN"), Map.entry(404, "NOT_FOUND"), Map.entry(409, "CONFLICT"),
                Map.entry(422, "VALIDATION_FAILED"), Map.entry(429, "RATE_LIMITED"),
                Map.entry(500, "SERVICE_UNAVAILABLE"), Map.entry(502, "SERVICE_UNAVAILABLE"),
                Map.entry(503, "SERVICE_UNAVAILABLE"), Map.entry(418, "INTERNAL"));
        attendu.forEach((status, code) ->
                assertEquals(code, ErrorMapper.map(status, json("{}")).code(), "HTTP " + status));
    }

    @Test
    void leCodeMetierEstConserveDansReason() {
        ErrorMapper.Mapped m = ErrorMapper.map(401, json("{\"code\":\"INVALID_CREDENTIALS\"}"));
        assertEquals("UNAUTHENTICATED", m.code());
        assertEquals("INVALID_CREDENTIALS", m.extensions().get("reason"));
    }

    @Test
    void unCodeQuiNEstPasUnCodeMetierEstIgnore() {
        assertFalse(ErrorMapper.map(403, json("{\"code\":\"pas un code\"}")).extensions().containsKey("reason"));
        assertFalse(ErrorMapper.map(403, json("{\"code\":\"<script>\"}")).extensions().containsKey("reason"));
    }

    @Test
    void lesErreursDeChampsSontExposees() {
        byte[] body = json("{\"code\":\"VALIDATION_ERROR\",\"errors\":["
                + "{\"field\":\"email\",\"message\":\"invalide\"},{\"message\":\"sans champ\"}]}");
        ErrorMapper.Mapped m = ErrorMapper.map(400, body);
        assertEquals("VALIDATION_FAILED", m.code());
        assertEquals(List.of(Map.of("field", "email", "message", "invalide")), m.extensions().get("fields"));
    }

    @Test
    void uneErreur5xxNeFuitAucunDetailInterne() {
        ErrorMapper.Mapped m = ErrorMapper.map(500,
                json("{\"code\":\"SQL_FAILURE\",\"detail\":\"select * from credentials\"}"));
        assertEquals("SERVICE_UNAVAILABLE", m.code());
        assertTrue(m.extensions().isEmpty());
        assertFalse(m.message().contains("select"));
    }

    @Test
    void uneReponseSansCorpsOuIllisibleNePlantePas() {
        assertEquals("NOT_FOUND", ErrorMapper.map(404, null).code());
        assertEquals("NOT_FOUND", ErrorMapper.map(404, new byte[0]).code());
        assertEquals("CONFLICT", ErrorMapper.map(409, json("<html>pas du json")).code());
    }
}
