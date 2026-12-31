package cm.lightway.navigation_service.scoring;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.InputStream;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TripFixturesTest {

    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final List<String> FIXTURES = List.of(
            "trip-no-speeding.json",
            "trip-brief-speeding.json",
            "trip-prolonged-speeding.json",
            "trip-segment-without-limit.json",
            "trip-imprecise-gps.json"
    );

    @Test
    void loadsTheFiveSharedTrips() throws Exception {
        for (String fixture : FIXTURES) {
            JsonNode trip = read(fixture);
            assertEquals(fixture.replace(".json", ""), trip.path("name").asString(), fixture);
            assertTrue(trip.path("points").isArray(), fixture + " : points");
            assertTrue(trip.path("points").size() >= 20, fixture + " : au moins 20 positions");

            Instant startedAt = Instant.parse(trip.path("startedAt").asString());
            Instant endedAt = Instant.parse(trip.path("endedAt").asString());
            assertTrue(Duration.between(startedAt, endedAt).toMinutes() >= 2, fixture + " : durée minimale");

            JsonNode first = trip.path("points").get(0);
            JsonNode last = trip.path("points").get(trip.path("points").size() - 1);
            assertEquals(1, first.path("seq").asInt(), fixture + " : premier seq");
            assertTrue(last.path("seq").asInt() >= 20, fixture + " : dernier seq");
            assertTrue(distanceMeters(first, last) >= 500, fixture + " : distance minimale");
            assertNotNull(trip.path("expected"), fixture + " : résultat attendu");
        }
    }

    @Test
    void briefSpeedingLastsLessThanFiveSeconds() throws Exception {
        JsonNode trip = read("trip-brief-speeding.json");
        long speedingPoints = 0;
        for (JsonNode point : trip.path("points")) {
            if (point.path("speedKmh").asDouble() > trip.path("limitKmh").asDouble() + 5) {
                speedingPoints++;
            }
        }
        assertEquals(3, speedingPoints);
    }

    @Test
    void prolongedSpeedingLastsAtLeastFiveSeconds() throws Exception {
        JsonNode trip = read("trip-prolonged-speeding.json");
        long speedingPoints = 0;
        for (JsonNode point : trip.path("points")) {
            if (point.path("speedKmh").asDouble() > trip.path("limitKmh").asDouble() + 5) {
                speedingPoints++;
            }
        }
        assertTrue(speedingPoints >= 5);
        assertEquals(1, trip.path("expected").path("speedingEvents").asInt());
    }

    @Test
    void unknownLimitHasNoReliableCoverage() throws Exception {
        JsonNode trip = read("trip-segment-without-limit.json");
        assertEquals("AUCUNE", trip.path("reliability").asString());
        assertTrue(trip.path("limitKmh").isNull());
        assertEquals(false, trip.path("expected").path("criterionEvaluated").asBoolean());
    }

    @Test
    void impreciseGpsExceedsAccuracyThreshold() throws Exception {
        JsonNode trip = read("trip-imprecise-gps.json");
        for (JsonNode point : trip.path("points")) {
            assertTrue(point.path("accuracyM").asDouble() > 30, "précision trop bonne pour ce cas");
        }
    }

    private static JsonNode read(String fixture) throws Exception {
        String path = "/fixtures/" + fixture;
        try (InputStream input = TripFixturesTest.class.getResourceAsStream(path)) {
            assertNotNull(input, "fixture absente : " + fixture);
            return JSON.readTree(input);
        }
    }

    private static double distanceMeters(JsonNode first, JsonNode last) {
        double lat1 = Math.toRadians(first.path("latitude").asDouble());
        double lat2 = Math.toRadians(last.path("latitude").asDouble());
        double deltaLat = lat2 - lat1;
        double deltaLon = Math.toRadians(last.path("longitude").asDouble() - first.path("longitude").asDouble());
        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2)
                + Math.cos(lat1) * Math.cos(lat2) * Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2);
        return 6371000 * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
