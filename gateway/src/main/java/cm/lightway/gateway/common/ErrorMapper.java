package cm.lightway.gateway.common;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public final class ErrorMapper {
    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final Pattern BUSINESS_CODE = Pattern.compile("^[A-Z][A-Z0-9_]{2,63}$");

    public record Mapped(
        String code,
        String message,
        Map<String, Object> extensions) {}

    private ErrorMapper() {}

    public static Mapped map(int status, byte[] body) {
        JsonNode problem = parse(body);
        Map<String, Object> ext = new LinkedHashMap<>();
        String reason = problem.path("code").asString("");
        if (BUSINESS_CODE.matcher(reason).matches()) ext.put("reason", reason);

        return switch (status) {
            case 400, 422 -> {
                List<Map<String, String>> fields = new ArrayList<>();
                for (JsonNode e : problem.path("errors")) {
                    if (e.path("field").isTextual()) {
                        fields.add(Map.of("field", e.get("field").asString(), "message", e.path("message").asString("")));
                    }
                }
                if (!fields.isEmpty()) ext.put("fields", fields);
                yield new Mapped("VALIDATION_FAILED", "Données invalides", ext);
            }
            case 401 -> new Mapped("UNAUTHENTICATED", "Authentification requise ou identifiants invalides", ext);
            case 403 -> new Mapped("FORBIDDEN", "Accès refusé", ext);
            case 404 -> new Mapped("NOT_FOUND", "Ressource introuvable", ext);
            case 409 -> new Mapped("CONFLICT", "Conflit avec l'état actuel de la ressource", ext);
            case 429 -> new Mapped("RATE_LIMITED", "Trop de tentatives, réessayez plus tard", ext);
            default -> status >= 500
                ? new Mapped("SERVICE_UNAVAILABLE", "Service momentanément indisponible", Map.of())
                : new Mapped("INTERNAL", "Erreur interne", Map.of());
        };
    }

    private static JsonNode parse(byte[] body) {
        try {
            return body == null || body.length == 0 ? JSON.createObjectNode() : JSON.readTree(body);
        } catch (Exception e) {
            return JSON.createObjectNode();
        }
    }
}
