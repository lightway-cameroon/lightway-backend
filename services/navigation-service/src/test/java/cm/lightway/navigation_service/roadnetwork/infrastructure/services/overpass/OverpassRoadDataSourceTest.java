package cm.lightway.navigation_service.roadnetwork.infrastructure.services.overpass;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSegment;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OverpassRoadDataSourceTest {

    @Test
    void parsesTheLocalOverpassResponseAndSkipsUnsupportedOrShortWays() throws IOException {
        String json;
        InputStream resource = getClass().getResourceAsStream("/overpass-response.json");
        assertNotNull(resource);
        try (InputStream input = resource) {
            json = new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }

        Clock clock = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);
        OverpassRoadDataSource dataSource = new OverpassRoadDataSource(clock, "http://localhost");

        List<RoadSegment> segments = dataSource.parseResponse(json);

        assertEquals(3, segments.size());
        RoadSegment reversedWay = segments.getFirst();
        assertEquals(12345L, reversedWay.osmWayId());
        assertEquals(RoadType.PRIMAIRE, reversedWay.roadType());
        assertEquals("Route exemple", reversedWay.name());
        assertTrue(reversedWay.oneWay());
        assertEquals(80, reversedWay.osmLimitKmh());
        assertEquals(3.82, reversedWay.geometry().getFirst().latitude(), 1e-9);
        assertEquals(11.52, reversedWay.geometry().getFirst().longitude(), 1e-9);
        assertEquals(clock.instant(), reversedWay.fetchedAt());
        assertNull(reversedWay.zoneId());

        RoadSegment oneWay = segments.get(1);
        assertEquals(23456L, oneWay.osmWayId());
        assertTrue(oneWay.oneWay());
        assertNull(oneWay.osmLimitKmh());
        assertFalse(oneWay.geometry().isEmpty());
        assertEquals(3.83, oneWay.geometry().getFirst().latitude(), 1e-9);

        RoadSegment twoWay = segments.get(2);
        assertEquals(56789L, twoWay.osmWayId());
        assertFalse(twoWay.oneWay());
    }
}