package cm.lightway.navigation_service.roadnetwork.infrastructure.services.speedlimitimport;

import cm.lightway.navigation_service.roadnetwork.domain.entities.SpeedLimitImportEntry;
import cm.lightway.navigation_service.roadnetwork.domain.entities.SpeedLimitImportIssue;
import cm.lightway.navigation_service.roadnetwork.domain.entities.SpeedLimitImportParseResult;
import cm.lightway.navigation_service.roadnetwork.domain.enums.SpeedLimitImportFormat;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.SpeedLimitImportParser;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
public class SpeedLimitImportParserAdapter implements SpeedLimitImportParser {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public SpeedLimitImportParseResult parse(String content, SpeedLimitImportFormat format) {
        if (content == null || content.isBlank()) {
            return new SpeedLimitImportParseResult(List.of(), List.of(new SpeedLimitImportIssue(1, "FICHIER_VIDE")));
        }
        return switch (format) {
            case CSV -> parseCsv(content);
            case GEOJSON -> parseGeoJson(content);
        };
    }

    private static SpeedLimitImportParseResult parseCsv(String content) {
        String[] lines = content.split("\\R", -1);
        int headerIndex = -1;
        List<String> headers = List.of();
        for (int index = 0; index < lines.length; index++) {
            if (!lines[index].isBlank()) {
                headerIndex = index;
                try {
                    headers = parseCsvRecord(lines[index]);
                } catch (IllegalArgumentException exception) {
                    return new SpeedLimitImportParseResult(List.of(),
                            List.of(new SpeedLimitImportIssue(index + 1, "ENTETE_INVALIDE")));
                }
                break;
            }
        }
        if (headerIndex < 0) {
            return new SpeedLimitImportParseResult(List.of(), List.of(new SpeedLimitImportIssue(1, "FICHIER_VIDE")));
        }

        Map<String, Integer> columns = columnIndexes(headers);
        Integer latitudeIndex = findColumn(columns, "latitude", "lat");
        Integer longitudeIndex = findColumn(columns, "longitude", "lon", "lng");
        Integer limitIndex = findColumn(columns, "limit_kmh", "limitkmh", "speed_limit_kmh", "speed_limit");
        Integer reasonIndex = findColumn(columns, "reason", "motif");
        if (latitudeIndex == null || longitudeIndex == null || limitIndex == null) {
            return new SpeedLimitImportParseResult(List.of(),
                    List.of(new SpeedLimitImportIssue(headerIndex + 1, "ENTETE_INVALIDE")));
        }

        List<SpeedLimitImportEntry> entries = new ArrayList<>();
        List<SpeedLimitImportIssue> errors = new ArrayList<>();
        for (int index = headerIndex + 1; index < lines.length; index++) {
            if (lines[index].isBlank()) {
                continue;
            }
            int line = index + 1;
            try {
                List<String> values = parseCsvRecord(lines[index]);
                double latitude = parseCoordinate(valueAt(values, latitudeIndex));
                double longitude = parseCoordinate(valueAt(values, longitudeIndex));
                validateCoordinates(latitude, longitude);
                entries.add(new SpeedLimitImportEntry(
                        line,
                        latitude,
                        longitude,
                        parseLimit(valueAt(values, limitIndex)),
                        parseReason(valueAt(values, reasonIndex))));
            } catch (InvalidImportRecordException exception) {
                errors.add(new SpeedLimitImportIssue(line, exception.reason));
            } catch (IllegalArgumentException exception) {
                errors.add(new SpeedLimitImportIssue(line, "LIGNE_CSV_INVALIDE"));
            }
        }
        return new SpeedLimitImportParseResult(entries, errors);
    }

    private SpeedLimitImportParseResult parseGeoJson(String content) {
        JsonNode root;
        try {
            root = objectMapper.readTree(content);
        } catch (JsonProcessingException exception) {
            int line = exception.getLocation() == null ? 1 : exception.getLocation().getLineNr();
            return new SpeedLimitImportParseResult(List.of(),
                    List.of(new SpeedLimitImportIssue(Math.max(1, line), "GEOJSON_INVALIDE")));
        }

        JsonNode features = root == null ? null : root.path("features");
        if (root != null && "Feature".equals(root.path("type").asText())) {
            features = objectMapper.createArrayNode().add(root);
        }
        if (features == null || !features.isArray()) {
            return new SpeedLimitImportParseResult(List.of(), List.of(new SpeedLimitImportIssue(1, "GEOJSON_INVALIDE")));
        }

        List<SpeedLimitImportEntry> entries = new ArrayList<>();
        List<SpeedLimitImportIssue> errors = new ArrayList<>();
        int line = 0;
        for (JsonNode feature : features) {
            line++;
            try {
                JsonNode geometry = feature.path("geometry");
                JsonNode coordinates = geometry.path("coordinates");
                if (!"Point".equals(geometry.path("type").asText())
                        || !coordinates.isArray() || coordinates.size() < 2
                        || !coordinates.get(0).isNumber() || !coordinates.get(1).isNumber()) {
                    throw new InvalidImportRecordException("GEOMETRIE_INVALIDE");
                }
                JsonNode properties = feature.path("properties");
                double latitude = parseCoordinate(coordinates.get(1).asText());
                double longitude = parseCoordinate(coordinates.get(0).asText());
                validateCoordinates(latitude, longitude);
                entries.add(new SpeedLimitImportEntry(
                        line,
                        latitude,
                        longitude,
                        parseLimit(firstProperty(properties, "limitKmh", "limit_kmh", "speed_limit_kmh", "speed_limit")),
                        parseReason(firstProperty(properties, "reason", "motif"))));
            } catch (InvalidImportRecordException exception) {
                errors.add(new SpeedLimitImportIssue(line, exception.reason));
            } catch (IllegalArgumentException exception) {
                errors.add(new SpeedLimitImportIssue(line, "FEATURE_INVALIDE"));
            }
        }
        return new SpeedLimitImportParseResult(entries, errors);
    }

    private static List<String> parseCsvRecord(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder value = new StringBuilder();
        boolean quoted = false;
        for (int index = 0; index < line.length(); index++) {
            char character = line.charAt(index);
            if (character == '"') {
                if (quoted && index + 1 < line.length() && line.charAt(index + 1) == '"') {
                    value.append('"');
                    index++;
                } else {
                    quoted = !quoted;
                }
            } else if (character == ',' && !quoted) {
                values.add(value.toString().trim());
                value.setLength(0);
            } else {
                value.append(character);
            }
        }
        if (quoted) {
            throw new IllegalArgumentException("Guillemet CSV non fermé");
        }
        values.add(value.toString().trim());
        return values;
    }

    private static Map<String, Integer> columnIndexes(List<String> headers) {
        Map<String, Integer> columns = new HashMap<>();
        for (int index = 0; index < headers.size(); index++) {
            String name = headers.get(index).trim().toLowerCase(Locale.ROOT)
                    .replace(' ', '_').replace('-', '_');
            columns.putIfAbsent(name, index);
        }
        return columns;
    }

    private static Integer findColumn(Map<String, Integer> columns, String... names) {
        for (String name : names) {
            Integer index = columns.get(name);
            if (index != null) {
                return index;
            }
        }
        return null;
    }

    private static String valueAt(List<String> values, Integer index) {
        return index == null || index >= values.size() ? null : values.get(index);
    }

    private static String parseReason(String value) {
        String reason = value == null || value.isBlank() ? null : value.trim();
        if (reason != null && reason.length() > 500) {
            throw new InvalidImportRecordException("MOTIF_TROP_LONG");
        }
        return reason;
    }

    private static double parseCoordinate(String value) {
        if (value == null || value.isBlank()) {
            throw new InvalidImportRecordException("COORDONNEES_OBLIGATOIRES");
        }
        try {
            double coordinate = Double.parseDouble(value.trim());
            if (!Double.isFinite(coordinate)) {
                throw new NumberFormatException("Coordonnée non finie");
            }
            return coordinate;
        } catch (NumberFormatException exception) {
            throw new InvalidImportRecordException("COORDONNEES_INVALIDES");
        }
    }

    private static void validateCoordinates(double latitude, double longitude) {
        try {
            GeoPoint.of(latitude, longitude);
        } catch (RuntimeException exception) {
            throw new InvalidImportRecordException("COORDONNEES_INVALIDES");
        }
    }

    private static int parseLimit(String value) {
        if (value == null || value.isBlank()) {
            throw new InvalidImportRecordException("LIMITE_OBLIGATOIRE");
        }
        try {
            int limit = new BigDecimal(value.trim()).intValueExact();
            if (limit < 5 || limit > 130) {
                throw new InvalidImportRecordException("LIMITE_INVALIDE");
            }
            return limit;
        } catch (NumberFormatException | ArithmeticException exception) {
            throw new InvalidImportRecordException("LIMITE_INVALIDE");
        }
    }

    private static String firstProperty(JsonNode properties, String... names) {
        for (String name : names) {
            JsonNode value = properties.path(name);
            if (!value.isMissingNode() && !value.isNull()) {
                return value.asText();
            }
        }
        return null;
    }

    private static final class InvalidImportRecordException extends IllegalArgumentException {
        private final String reason;

        private InvalidImportRecordException(String reason) {
            this.reason = reason;
        }
    }
}