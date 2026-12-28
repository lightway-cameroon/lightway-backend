package cm.lightway.navigation_service.roadnetwork.infrastructure.services.overpass;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MaxSpeedParserTest {

    @Test
    void parsesKilometersPerHourAndConvertsMilesPerHour() {
        assertEquals(50, MaxSpeedParser.parse("50"));
        assertEquals(80, MaxSpeedParser.parse("50 mph"));
    }

    @Test
    void rejectsNonNumericAndImplicitValues() {
        assertNull(MaxSpeedParser.parse("none"));
        assertNull(MaxSpeedParser.parse("signals"));
        assertNull(MaxSpeedParser.parse("walk"));
        assertNull(MaxSpeedParser.parse("CM:urban"));
        assertNull(MaxSpeedParser.parse("50;70"));
        assertNull(MaxSpeedParser.parse(""));
        assertNull(MaxSpeedParser.parse("   "));
        assertNull(MaxSpeedParser.parse(null));
    }
}