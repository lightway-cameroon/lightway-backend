package cm.lightway.navigation_service.roadnetwork.infrastructure.services.overpass;

import cm.lightway.navigation_service.roadnetwork.domain.entities.Place;
import cm.lightway.navigation_service.roadnetwork.domain.enums.PlaceType;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.PlaceSearchUnavailableException;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.PlaceSearchSource;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class OverpassPlaceSearchSource implements PlaceSearchSource {

    private static final double NEARBY_RADIUS_METERS = 25_000;

    private final OverpassClient overpassClient;
    private final ObjectMapper objectMapper;
    private final Clock clock;
    private final Duration validity;

    @Autowired
    public OverpassPlaceSearchSource(
            OverpassClient overpassClient,
            Clock clock,
            @Value("${navigation.place.validity-days:7}") long validityDays) {
        this(overpassClient, clock, Duration.ofDays(validityDays));
    }

    OverpassPlaceSearchSource(OverpassClient overpassClient, Clock clock, Duration validity) {
        if (validity.isZero() || validity.isNegative()) {
            throw new IllegalArgumentException("La durée de validité des lieux doit être positive");
        }
        this.overpassClient = overpassClient;
        this.objectMapper = new ObjectMapper();
        this.clock = clock;
        this.validity = validity;
    }

    @Override
    public List<Place> search(String text, GeoPoint nearOrNull) {
        try {
            return overpassClient.execute(buildQuery(text, nearOrNull), this::parseResponse);
        } catch (OverpassRequestFailedException exception) {
            throw new PlaceSearchUnavailableException("Le service de recherche de lieux est temporairement indisponible");
        }
    }

    List<Place> parseResponse(String response) throws JsonProcessingException {
        JsonNode elements = objectMapper.readTree(response).path("elements");
        if (!elements.isArray()) {
            throw new IllegalArgumentException("La réponse Overpass ne contient pas de liste d’éléments");
        }

        Instant loadedAt = clock.instant();
        Instant expiresAt = loadedAt.plus(validity);
        List<Place> places = new ArrayList<>();
        for (JsonNode element : elements) {
            String osmType = text(element, "type");
            JsonNode osmIdNode = element.path("id");
            String name = text(element.path("tags"), "name");
            if (!isSupportedOsmType(osmType) || !osmIdNode.canConvertToLong() || name == null || name.isBlank()) {
                continue;
            }

            GeoPoint position = readPosition(element);
            if (position == null) {
                continue;
            }

            Map<String, String> tags = readTags(element.path("tags"));
            places.add(new Place(
                    UUID.randomUUID(),
                    osmType,
                    osmIdNode.longValue(),
                    name.trim(),
                    address(tags),
                    mapType(tags),
                    position,
                    loadedAt,
                    expiresAt));
        }
        return List.copyOf(places);
    }

    static PlaceType mapType(Map<String, String> tags) {
        String place = normalized(tags.get("place"));
        String highway = normalized(tags.get("highway"));
        String amenity = normalized(tags.get("amenity"));
        String tourism = normalized(tags.get("tourism"));
        String barrier = normalized(tags.get("barrier"));

        if ("city".equals(place) || "town".equals(place)) {
            return PlaceType.VILLE;
        }
        if ("suburb".equals(place) || "neighbourhood".equals(place)) {
            return PlaceType.QUARTIER;
        }
        if ("rest_area".equals(highway)) {
            return PlaceType.AIRE_REPOS;
        }
        if ("toll_booth".equals(barrier)) {
            return PlaceType.PEAGE;
        }
        if ("fuel".equals(amenity)) {
            return PlaceType.STATION_SERVICE;
        }
        if ("hospital".equals(amenity) || "clinic".equals(amenity)) {
            return PlaceType.HOPITAL;
        }
        if ("hotel".equals(tourism)) {
            return PlaceType.HOTEL;
        }
        if ("police".equals(amenity) || "fire_station".equals(amenity)) {
            return PlaceType.POSTE_SECOURS;
        }
        if (highway != null) {
            return PlaceType.RUE;
        }
        if (tags.containsKey("shop") || tags.containsKey("office")) {
            return PlaceType.ENTREPRISE;
        }
        return PlaceType.AUTRE;
    }

    static String buildQuery(String text, GeoPoint nearOrNull) {
        String query = "[out:json][timeout:25];";
        String nameFilter = "[\"name\"~\"" + escapeRegex(text) + "\",i]";
        if (nearOrNull == null) {
            return query + "area[\"ISO3166-1\"=\"CM\"][admin_level=2]->.cm;"
                    + "nwr(area.cm)" + nameFilter + ";out tags center 50;";
        }
        return query + "(nwr" + nameFilter + "(around:" + coordinate(NEARBY_RADIUS_METERS)
                + "," + coordinate(nearOrNull.latitude())
                + "," + coordinate(nearOrNull.longitude()) + "););out tags center 50;";
    }

    private static String escapeRegex(String text) {
        StringBuilder escaped = new StringBuilder(text.length());
        for (int index = 0; index < text.length(); index++) {
            char character = text.charAt(index);
            if ("\\.^$|?*+()[]{}".indexOf(character) >= 0) {
                escaped.append('\\');
            }
            escaped.append(character);
        }
        return escaped.toString();
    }

    private static String coordinate(double value) {
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }

    private static GeoPoint readPosition(JsonNode element) {
        JsonNode location = element.path("center");
        if (!location.isObject()) {
            location = element;
        }
        JsonNode latitude = location.path("lat");
        JsonNode longitude = location.path("lon");
        if (!latitude.isNumber() || !longitude.isNumber()) {
            return null;
        }
        try {
            return GeoPoint.of(latitude.doubleValue(), longitude.doubleValue());
        } catch (RuntimeException exception) {
            return null;
        }
    }

    private static Map<String, String> readTags(JsonNode tagNode) {
        Map<String, String> tags = new HashMap<>();
        Iterator<String> fields = tagNode.fieldNames();
        while (fields.hasNext()) {
            String field = fields.next();
            JsonNode value = tagNode.path(field);
            if (!value.isNull()) {
                tags.put(field, value.asText());
            }
        }
        return tags;
    }

    private static String address(Map<String, String> tags) {
        String fullAddress = tags.get("addr:full");
        if (fullAddress != null && !fullAddress.isBlank()) {
            return fullAddress.trim();
        }

        List<String> parts = new ArrayList<>();
        String houseNumber = tags.get("addr:housenumber");
        String street = tags.get("addr:street");
        if (street != null && !street.isBlank()) {
            parts.add(houseNumber == null || houseNumber.isBlank() ? street : street + " " + houseNumber);
        } else if (houseNumber != null && !houseNumber.isBlank()) {
            parts.add(houseNumber);
        }
        addIfPresent(parts, tags.get("addr:postcode"));
        addIfPresent(parts, tags.get("addr:city"));
        return parts.isEmpty() ? null : String.join(", ", parts);
    }

    private static void addIfPresent(List<String> parts, String value) {
        if (value != null && !value.isBlank()) {
            parts.add(value.trim());
        }
    }

    private static boolean isSupportedOsmType(String osmType) {
        return "node".equals(osmType) || "way".equals(osmType) || "relation".equals(osmType);
    }

    private static String normalized(String value) {
        return value == null ? null : value.trim().toLowerCase(java.util.Locale.ROOT);
    }

    private static String text(JsonNode object, String field) {
        JsonNode value = object.path(field);
        return value.isMissingNode() || value.isNull() ? null : value.asText();
    }
}