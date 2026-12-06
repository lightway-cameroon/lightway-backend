package cm.lightway.utilisateurs.contract;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Assertions;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

final class EventContract {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    private EventContract() {
    }

    static void assertConforms(String type, Object envelope) {
        JsonNode schema = loadSchema(type);
        JsonNode actual = JSON.valueToTree(envelope);

        for (JsonNode name : schema.path("required")) {
            Assertions.assertFalse(actual.path(name.asString()).isMissingNode()
                    || actual.path(name.asString()).isNull(), type + " : champ requis absent : " + name.asString());
        }
        JsonNode typeConst = schema.path("properties").path("type").path("const");
        if (!typeConst.isMissingNode()) {
            Assertions.assertEquals(typeConst.asString(), actual.path("type").asString(), type + " : type");
        }
        JsonNode producerConst = schema.path("properties").path("producer").path("const");
        if (!producerConst.isMissingNode()) {
            Assertions.assertEquals(producerConst.asString(), actual.path("producer").asString(), type + " : producer");
        }
        Assertions.assertDoesNotThrow(() -> UUID.fromString(actual.path("eventId").asString()), type + " : eventId uuid");
        Assertions.assertTrue(actual.path("occurredAt").isTextual(), type + " : occurredAt doit être une chaîne ISO-8601");
        Assertions.assertDoesNotThrow(() -> Instant.parse(actual.path("occurredAt").asString()), type + " : occurredAt date-time");
        Assertions.assertTrue(actual.path("version").asInt(0) >= 1, type + " : version >= 1");

        JsonNode dataSchema = schema.path("properties").path("data");
        JsonNode data = actual.path("data");
        for (JsonNode name : dataSchema.path("required")) {
            String field = name.asString();
            JsonNode value = data.path(field);
            Assertions.assertFalse(value.isMissingNode() || value.isNull(), type + " : data." + field + " requis");
            checkField(type, field, dataSchema.path("properties").path(field), value);
        }
    }

    private static void checkField(String type, String field, JsonNode def, JsonNode value) {
        String label = type + " : data." + field;
        String expected = def.path("type").isTextual() ? def.path("type").asString() : null;
        if ("string".equals(expected)) {
            Assertions.assertTrue(value.isTextual(), label + " doit être une chaîne");
        } else if ("boolean".equals(expected)) {
            Assertions.assertTrue(value.isBoolean(), label + " doit être un booléen");
        } else if ("array".equals(expected)) {
            Assertions.assertTrue(value.isArray(), label + " doit être un tableau");
        }
        if ("uuid".equals(def.path("format").asString(""))) {
            Assertions.assertDoesNotThrow(() -> UUID.fromString(value.asString()), label + " uuid");
        }
        if (def.has("enum")) {
            boolean found = false;
            for (JsonNode allowed : def.path("enum")) {
                found |= allowed.asString().equals(value.asString());
            }
            Assertions.assertTrue(found, label + " hors enum : " + value);
        }
    }

    private static JsonNode loadSchema(String type) {
        Path dir = Path.of("").toAbsolutePath();
        while (dir != null && !Files.isDirectory(dir.resolve("contracts/events"))) {
            dir = dir.getParent();
        }
        Assertions.assertNotNull(dir, "Dossier contracts/events introuvable en remontant depuis le module");
        try {
            return JSON.readTree(Files.readAllBytes(dir.resolve("contracts/events/" + type + ".v1.json")));
        } catch (Exception e) {
            throw new AssertionError("Schéma illisible pour " + type, e);
        }
    }
}
