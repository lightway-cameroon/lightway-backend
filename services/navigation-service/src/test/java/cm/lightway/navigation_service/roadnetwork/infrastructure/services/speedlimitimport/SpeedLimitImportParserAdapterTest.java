package cm.lightway.navigation_service.roadnetwork.infrastructure.services.speedlimitimport;

import cm.lightway.navigation_service.roadnetwork.domain.enums.SpeedLimitImportFormat;
import cm.lightway.navigation_service.roadnetwork.infrastructure.services.speedlimit.SpeedLimitImportParserAdapter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SpeedLimitImportParserAdapterTest {

    private final SpeedLimitImportParserAdapter parser = new SpeedLimitImportParserAdapter();

    @Test
    void parsesCsvRowsIndividuallyAndKeepsValidRowsAfterAnInvalidOne() {
        var result = parser.parse("""
                latitude,longitude,limit_kmh,reason
                3.8,11.5,50,"Rue, principale"
                invalide,11.5,70,Incorrect
                3.81,11.51,80,Correct
                """, SpeedLimitImportFormat.CSV);

        assertEquals(2, result.entries().size());
        assertEquals("Rue, principale", result.entries().getFirst().reason());
        assertEquals(1, result.errors().size());
        assertEquals(3, result.errors().getFirst().line());
        assertEquals("COORDONNEES_INVALIDES", result.errors().getFirst().reason());
    }

    @Test
    void parsesGeoJsonFeaturesIndividuallyAndKeepsFeaturesAfterAnInvalidOne() {
        var result = parser.parse("""
                {"type":"FeatureCollection","features":[
                  {"type":"Feature","geometry":{"type":"Point","coordinates":[11.5,3.8]},"properties":{"limitKmh":50}},
                  {"type":"Feature","geometry":{"type":"LineString","coordinates":[[11.5,3.8],[11.6,3.9]]},"properties":{"limitKmh":70}},
                  {"type":"Feature","geometry":{"type":"Point","coordinates":[11.51,3.81]},"properties":{"limit_kmh":80,"reason":"Test"}}
                ]}
                """, SpeedLimitImportFormat.GEOJSON);

        assertEquals(2, result.entries().size());
        assertEquals(80, result.entries().getLast().limitKmh());
        assertEquals(1, result.errors().size());
        assertEquals(2, result.errors().getFirst().line());
        assertEquals("GEOMETRIE_INVALIDE", result.errors().getFirst().reason());
    }

    @Test
    void rejectsCoordinatesOutsideGeographicBoundsForOnlyThatFeature() {
        var result = parser.parse("""
                latitude,longitude,limit_kmh
                91,11,50
                3.8,11.5,50
                """, SpeedLimitImportFormat.CSV);

        assertEquals(1, result.entries().size());
        assertEquals(1, result.errors().size());
        assertEquals("COORDONNEES_INVALIDES", result.errors().getFirst().reason());
    }
}
