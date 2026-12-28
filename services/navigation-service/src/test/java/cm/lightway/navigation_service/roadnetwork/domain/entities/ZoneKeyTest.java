package cm.lightway.navigation_service.roadnetwork.domain.entities;

import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ZoneKeyTest {

    @Test
    void mapsCameroonCoordinatesToTheExpectedKey() {
        assertEquals(new ZoneKey(76, 230), ZoneKey.from(GeoPoint.of(3.848, 11.502)));
    }

    @Test
    void mapsPositiveBoundaryToTheCellStartingThere() {
        assertEquals(new ZoneKey(3, 0), ZoneKey.from(GeoPoint.of(0.15, 0.0)));
    }

    @Test
    void floorsNegativeCoordinates() {
        assertEquals(new ZoneKey(-1, -1), ZoneKey.from(GeoPoint.of(-0.01, -0.01)));
    }

    @Test
    void returnsCellBoundsAndCorners() {
        ZoneKey key = new ZoneKey(76, 230);

        assertEquals(3.80, key.south(), 1e-9);
        assertEquals(11.55, key.east(), 1e-9);
        assertEquals(GeoPoint.of(3.80, 11.50), key.area().getFirst().get(0));
        assertEquals(GeoPoint.of(3.80, 11.55), key.area().getFirst().get(1));
        assertEquals(GeoPoint.of(3.85, 11.55), key.area().getFirst().get(2));
        assertEquals(GeoPoint.of(3.85, 11.50), key.area().getFirst().get(3));
    }

    @Test
    void clampsAreaAtTheNorthLatitudeLimit() {
        assertEquals(4, new ZoneKey(1800, 0).area().getFirst().size());
    }
}
