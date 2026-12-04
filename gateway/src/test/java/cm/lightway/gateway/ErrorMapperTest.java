package cm.lightway.gateway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import cm.lightway.gateway.common.ErrorMapper;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;

class ErrorMapperTest {

    @ParameterizedTest
    @CsvSource({"400,VALIDATION_FAILED", "401,UNAUTHENTICATED", "403,FORBIDDEN", "404,NOT_FOUND",
            "409,CONFLICT", "429,RATE_LIMITED", "500,SERVICE_UNAVAILABLE", "503,SERVICE_UNAVAILABLE", "418,INTERNAL"})
    void statusToCode(int status, String code) {
        assertEquals(code, ErrorMapper.map(status, new byte[0]).code());
    }

    @Test
    void keepsBusinessReason() {
        var m = ErrorMapper.map(409, "{\"code\":\"EMAIL_ALREADY_USED\"}".getBytes(StandardCharsets.UTF_8));
        assertEquals("EMAIL_ALREADY_USED", m.extensions().get("reason"));
    }

    @ParameterizedTest
    @CsvSource({"401,INVALID_CREDENTIALS,UNAUTHENTICATED", "401,REFRESH_TOKEN_REUSE,UNAUTHENTICATED",
            "403,ACCOUNT_SUSPENDED,FORBIDDEN", "403,ACCOUNT_LOCKED,FORBIDDEN", "409,EMAIL_ALREADY_USED,CONFLICT"})
    void mapsAuthServiceCodes(int status, String reason, String code) {
        var m = ErrorMapper.map(status, ("{\"code\":\"" + reason + "\"}").getBytes(StandardCharsets.UTF_8));
        assertEquals(code, m.code());
        assertEquals(reason, m.extensions().get("reason"));
    }

    @Test
    void ignoresMalformedReasonAndBody() {
        assertFalse(ErrorMapper.map(409, "{\"code\":\"<script>\"}".getBytes(StandardCharsets.UTF_8)).extensions().containsKey("reason"));
        assertEquals("INTERNAL", ErrorMapper.map(418, "pas du json".getBytes(StandardCharsets.UTF_8)).code());
    }

    @Test
    void listsInvalidFields() {
        var m = ErrorMapper.map(400, "{\"errors\":[{\"field\":\"email\",\"message\":\"L'e-mail est invalide\"}]}".getBytes(StandardCharsets.UTF_8));
        assertEquals(1, ((java.util.List<?>) m.extensions().get("fields")).size());
    }

    @Test
    void hidesServerErrorDetails() {
        var m = ErrorMapper.map(500, "NullPointerException at ...".getBytes(StandardCharsets.UTF_8));
        assertFalse(m.message().contains("NullPointer"));
    }
}
