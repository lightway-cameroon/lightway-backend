package cm.lightway.navigation_service.roadnetwork.application;

import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.lookupspeedlimits.LookupSpeedLimits;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.lookupspeedlimits.LookupSpeedLimitsInput;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.BatchTooLargeException;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.SpeedLimitResolver;
import cm.lightway.navigation_service.shared.application.SpeedLimitLookup;
import cm.lightway.navigation_service.shared.domain.enums.Coverage;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;
import cm.lightway.navigation_service.shared.domain.enums.LimitSource;
import cm.lightway.navigation_service.shared.domain.enums.Reliability;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;
import cm.lightway.navigation_service.roadnetwork.domain.entities.SpeedLimit;
import cm.lightway.navigation_service.roadnetwork.domain.entities.SpeedLimitBatch;
import cm.lightway.navigation_service.shared.domain.exception.InvalidPointException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LookupSpeedLimitsTest {

    private LookupSpeedLimits lookupSpeedLimits;

    @BeforeEach
    void setUp() {
        SpeedLimitResolver resolver = points -> new SpeedLimitBatch(
                points.stream()
                        .map(point -> new SpeedLimit(50, LimitSource.OSM, Reliability.MOYENNE, "s1", RoadType.PRIMAIRE.name()))
                        .toList(),
                Coverage.COMPLETE
        );
        lookupSpeedLimits = new LookupSpeedLimits(resolver);
    }

    @Test
    void returnsOneLimitPerPointInOrder() {
        var output = lookupSpeedLimits.execute(new LookupSpeedLimitsInput(
                List.of(GeoPoint.of(3.848, 11.502), GeoPoint.of(3.849, 11.503))));

        assertEquals(2, output.batch().limits().size());
        assertEquals(50, output.batch().limits().get(0).limitKmh());
        assertEquals(Coverage.COMPLETE, output.batch().coverage());
    }

    @Test
    void rejectsMoreThanMaxBatch() {
        var tooMany = Collections.nCopies(SpeedLimitLookup.MAX_BATCH + 1, GeoPoint.of(3.8, 11.5));

        var error = assertThrows(BatchTooLargeException.class,
                () -> lookupSpeedLimits.execute(new LookupSpeedLimitsInput(tooMany)));

        assertEquals("BATCH_TOO_LARGE", error.code());
    }

    @Test
    void rejectsInvalidPoint() {
        assertThrows(InvalidPointException.class, () -> GeoPoint.of(91, 11.5));
        assertThrows(InvalidPointException.class, () -> new GeoPoint(3.8, 11.5, 400.0));
    }

    @Test
    void unknownLimitUsesLocalizedValues() {
        SpeedLimit unknown = SpeedLimit.unknown();

        assertEquals(LimitSource.INCONNUE, unknown.source());
        assertEquals(Reliability.AUCUNE, unknown.reliability());
    }
}
