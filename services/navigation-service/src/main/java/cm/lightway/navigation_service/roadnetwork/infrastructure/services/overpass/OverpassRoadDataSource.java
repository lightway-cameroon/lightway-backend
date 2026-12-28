package cm.lightway.navigation_service.roadnetwork.infrastructure.services.overpass;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSegment;
import cm.lightway.navigation_service.roadnetwork.domain.entities.ZoneKey;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.ZoneRefreshFailedException;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.RoadDataSource;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class OverpassRoadDataSource implements RoadDataSource {

    private static final String USER_AGENT = "LightWay-Navigation";
    private static final String DEFAULT_URL = "https://overpass-api.de/api/interpreter";
    private static final String OSM_HIGHWAY_VALUES =
            "motorway|trunk|primary|secondary|tertiary|unclassified|residential|living_street|"
                    + "motorway_link|trunk_link|primary_link|secondary_link|tertiary_link";
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(25);
    private static final int MAX_ATTEMPTS = 3;

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final Clock clock;
    private final OverpassCircuitBreaker circuitBreaker;
    private final String url;

    public OverpassRoadDataSource(
            Clock clock,
            @Value("${navigation.overpass.url:" + DEFAULT_URL + "}") String url) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(REQUEST_TIMEOUT);
        requestFactory.setReadTimeout(REQUEST_TIMEOUT);

        this.restClient = RestClient.builder()
                .requestFactory(requestFactory)
                .defaultHeader(HttpHeaders.USER_AGENT, USER_AGENT)
                .build();
        this.objectMapper = new ObjectMapper();
        this.clock = clock;
        this.circuitBreaker = new OverpassCircuitBreaker(clock);
        this.url = url;
    }

    @Override
    public List<RoadSegment> fetchSegments(ZoneKey zoneKey) throws ZoneRefreshFailedException {
        if (!circuitBreaker.isCallPermitted()) {
            throw new ZoneRefreshFailedException("Le service Overpass est temporairement indisponible");
        }

        String query = buildQuery(zoneKey);
        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            try {
                String response = restClient.post()
                        .uri(url)
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .body("data=" + URLEncoder.encode(query, StandardCharsets.UTF_8))
                        .retrieve()
                        .body(String.class);
                List<RoadSegment> segments = parseResponse(response);
                circuitBreaker.recordSuccess();
                return segments;
            } catch (Exception exception) {
                if (attempt == MAX_ATTEMPTS - 1) {
                    circuitBreaker.recordFailure();
                    throw new ZoneRefreshFailedException("Échec de la récupération des données routières");
                }
                try {
                    Thread.sleep(500L * (attempt + 1));
                } catch (InterruptedException interruptedException) {
                    Thread.currentThread().interrupt();
                    throw new ZoneRefreshFailedException("Échec de la récupération des données routières");
                }
            }
        }

        throw new ZoneRefreshFailedException("Échec de la récupération des données routières");
    }

    List<RoadSegment> parseResponse(String response) throws JsonProcessingException {
        JsonNode elements = objectMapper.readTree(response).path("elements");
        if (!elements.isArray()) {
            throw new IllegalArgumentException("La réponse Overpass ne contient pas de liste d’éléments");
        }

        Instant fetchedAt = clock.instant();
        List<RoadSegment> segments = new ArrayList<>();
        for (JsonNode element : elements) {
            JsonNode tags = element.path("tags");
            Optional<RoadType> roadType = RoadType.fromOsmValue(text(tags, "highway"));
            if (roadType.isEmpty()) {
                continue;
            }

            JsonNode osmId = element.path("id");
            if (!osmId.canConvertToLong()) {
                throw new IllegalArgumentException("Un tronçon Overpass ne contient pas d’identifiant valide");
            }

            List<GeoPoint> geometry = readGeometry(element.path("geometry"));
            if (geometry.size() < 2) {
                continue;
            }

            String oneWayValue = text(tags, "oneway");
            if (oneWayValue != null) {
                oneWayValue = oneWayValue.trim();
            }
            boolean oneWay = "yes".equalsIgnoreCase(oneWayValue) || "-1".equals(oneWayValue);
            if ("-1".equals(oneWayValue)) {
                Collections.reverse(geometry);
            }

            segments.add(new RoadSegment(
                    UUID.randomUUID(),
                    null,
                    osmId.longValue(),
                    geometry,
                    roadType.get(),
                    text(tags, "name"),
                    oneWay,
                    MaxSpeedParser.parse(text(tags, "maxspeed")),
                    fetchedAt));
        }
        return List.copyOf(segments);
    }

    private static String buildQuery(ZoneKey zoneKey) {
        double north = Math.min(zoneKey.north(), 90.0);
        double east = Math.min(zoneKey.east(), 180.0);
        return "[out:json][timeout:25]; way[\"highway\"~\"^(" + OSM_HIGHWAY_VALUES + ")$\"]("
                + coordinate(zoneKey.south()) + "," + coordinate(zoneKey.west()) + ","
                + coordinate(north) + "," + coordinate(east) + "); out tags geom;";
    }

    private static String coordinate(double value) {
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }

    private static List<GeoPoint> readGeometry(JsonNode geometryNode) {
        if (!geometryNode.isArray()) {
            return List.of();
        }

        List<GeoPoint> geometry = new ArrayList<>();
        for (JsonNode point : geometryNode) {
            JsonNode latitude = point.path("lat");
            JsonNode longitude = point.path("lon");
            if (latitude.isNumber() && longitude.isNumber()) {
                geometry.add(GeoPoint.of(latitude.doubleValue(), longitude.doubleValue()));
            }
        }
        return geometry;
    }

    private static String text(JsonNode object, String field) {
        JsonNode value = object.path(field);
        return value.isMissingNode() || value.isNull() ? null : value.asText();
    }
}
