package cm.lightway.navigation_service.roadnetwork.domain.enums;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoadTypeTest {

    @Test
    void exposesOnlySupportedRoadTypesAndOsmValues() {
        assertEquals(List.of(
                RoadType.AUTOROUTE,
                RoadType.ROUTE_NATIONALE,
                RoadType.PRIMAIRE,
                RoadType.SECONDAIRE,
                RoadType.TERTIAIRE,
                RoadType.NON_CLASSEE,
                RoadType.RESIDENTIELLE,
                RoadType.ZONE_DE_RENCONTRE), List.of(RoadType.values()));
        assertEquals(List.of("motorway", "motorway_link"), RoadType.AUTOROUTE.osmValues());
        assertEquals(List.of("trunk", "trunk_link"), RoadType.ROUTE_NATIONALE.osmValues());
        assertEquals(List.of("primary", "primary_link"), RoadType.PRIMAIRE.osmValues());
        assertEquals(List.of("secondary", "secondary_link"), RoadType.SECONDAIRE.osmValues());
        assertEquals(List.of("tertiary", "tertiary_link"), RoadType.TERTIAIRE.osmValues());
        assertEquals(List.of("unclassified"), RoadType.NON_CLASSEE.osmValues());
        assertEquals(List.of("residential"), RoadType.RESIDENTIELLE.osmValues());
        assertEquals(List.of("living_street"), RoadType.ZONE_DE_RENCONTRE.osmValues());
    }

    @Test
    void findsOsmValueAfterTrimmingAndLowercasing() {
        assertEquals(Optional.of(RoadType.AUTOROUTE), RoadType.fromOsmValue(" MoToRwAy_Link "));
    }

    @Test
    void returnsEmptyForNullOrUnsupportedOsmValue() {
        assertTrue(RoadType.fromOsmValue(null).isEmpty());
        assertTrue(RoadType.fromOsmValue("footway").isEmpty());
    }
}