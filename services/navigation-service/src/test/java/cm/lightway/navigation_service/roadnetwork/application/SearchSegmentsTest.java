package cm.lightway.navigation_service.roadnetwork.application;

import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.ensurezoneloaded.EnsureZoneLoadedInput;
import cm.lightway.navigation_service.roadnetwork.application.usecases.commands.ensurezoneloaded.ZoneLoading;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.searchsegments.SearchSegments;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.searchsegments.SearchSegmentsInput;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.searchsegments.SearchSegmentsOutput;
import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSegment;
import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSegmentMatch;
import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSegmentSearchPage;
import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSpeedOverride;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.InvalidSegmentSearchRequestException;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.InvalidSearchTextException;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.ZoneRefreshFailedException;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.RoadSegmentSearchRepository;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.SpeedOverrideRepository;
import cm.lightway.navigation_service.shared.domain.exception.InvalidPointException;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class SearchSegmentsTest {

    private RoadSegmentSearchRepository segmentRepository;
    private SpeedOverrideRepository overrideRepository;
    private ZoneLoading zoneLoading;
    private SearchSegments searchSegments;

    @BeforeEach
    void setUp() {
        segmentRepository = mock(RoadSegmentSearchRepository.class);
        overrideRepository = mock(SpeedOverrideRepository.class);
        zoneLoading = mock(ZoneLoading.class);
        searchSegments = new SearchSegments(segmentRepository, overrideRepository, zoneLoading);
    }

    @Test
    void loadsZoneBeforeReturningNearbySegments() {
        GeoPoint point = GeoPoint.of(3.848, 11.502);
        RoadSegment segment = segment();
        when(segmentRepository.findNearestWithin25Meters(point, 5))
                .thenReturn(List.of(new RoadSegmentMatch(segment, 8.5)));
        when(overrideRepository.findActiveBySegmentId(segment.id())).thenReturn(Optional.empty());

        SearchSegmentsOutput result = searchSegments.execute(new SearchSegmentsInput(
                point.latitude(), point.longitude(), null, null, 0, 20));

        var callOrder = inOrder(zoneLoading, segmentRepository);
        callOrder.verify(zoneLoading).execute(new EnsureZoneLoadedInput(point));
        callOrder.verify(segmentRepository).findNearestWithin25Meters(point, 5);
        assertEquals(1, result.segments().size());
        assertEquals(segment, result.segments().getFirst().segment());
        assertEquals(8.5, result.segments().getFirst().distanceM());
        assertTrue(result.available());
        assertEquals(5, result.size());
    }

    @Test
    void returnsCachedNearbySegmentsWhenZoneRefreshFails() {
        GeoPoint point = GeoPoint.of(3.848, 11.502);
        doThrow(new ZoneRefreshFailedException("Overpass indisponible"))
                .when(zoneLoading).execute(any(EnsureZoneLoadedInput.class));
        when(segmentRepository.findNearestWithin25Meters(point, 5)).thenReturn(List.of());

        SearchSegmentsOutput result = searchSegments.execute(new SearchSegmentsInput(
                point.latitude(), point.longitude(), null, null, 0, 20));

        assertTrue(result.segments().isEmpty());
        assertFalse(result.available());
        assertEquals(0, result.totalElements());
    }

    @Test
    void searchesByNormalizedNameAndIncludesActiveOverride() {
        RoadSegment segment = segment();
        when(segmentRepository.searchByName("cote centrale", RoadType.PRIMAIRE, 1, 25))
                .thenReturn(new RoadSegmentSearchPage(List.of(segment), 3));
        when(overrideRepository.findActiveBySegmentId(segment.id()))
                .thenReturn(Optional.of(new RoadSpeedOverride(
                        UUID.randomUUID(), segment.id(), 60, true, "travaux", UUID.randomUUID(), Instant.EPOCH)));

        SearchSegmentsOutput result = searchSegments.execute(new SearchSegmentsInput(
                null, null, "Côté Centrale", RoadType.PRIMAIRE, 1, 25));

        verifyNoInteractions(zoneLoading);
        assertEquals(3, result.totalElements());
        assertEquals(60, result.segments().getFirst().activeOverrideKmh());
        assertNull(result.segments().getFirst().distanceM());
        assertTrue(result.available());
    }

    @Test
    void rejectsMissingOrConflictingSearchModes() {
        assertThrows(InvalidSegmentSearchRequestException.class,
                () -> searchSegments.execute(new SearchSegmentsInput(null, null, null, null, 0, 20)));
        assertThrows(InvalidSegmentSearchRequestException.class,
                () -> searchSegments.execute(new SearchSegmentsInput(3.8, 11.5, "route", null, 0, 20)));
        assertThrows(InvalidSegmentSearchRequestException.class,
                () -> searchSegments.execute(new SearchSegmentsInput(3.8, null, null, null, 0, 20)));
    }

    @Test
    void rejectsShortNamesAndInvalidPagination() {
        assertThrows(InvalidSearchTextException.class,
                () -> searchSegments.execute(new SearchSegmentsInput(null, null, "ab", null, 0, 20)));
        assertThrows(InvalidSegmentSearchRequestException.class,
                () -> searchSegments.execute(new SearchSegmentsInput(null, null, "route", null, 0, 101)));
    }

    @Test
    void rejectsCoordinatesOutsideGeographicBounds() {
        assertThrows(InvalidPointException.class,
                () -> searchSegments.execute(new SearchSegmentsInput(91.0, 11.5, null, null, 0, 20)));
    }

    private static RoadSegment segment() {
        return new RoadSegment(UUID.randomUUID(), UUID.randomUUID(), 1001L,
                List.of(GeoPoint.of(3.848, 11.502), GeoPoint.of(3.849, 11.503)),
                RoadType.PRIMAIRE, "Côté Centrale", false, null, Instant.EPOCH);
    }
}