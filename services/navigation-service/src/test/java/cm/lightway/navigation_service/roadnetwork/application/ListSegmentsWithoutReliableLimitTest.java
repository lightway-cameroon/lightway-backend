package cm.lightway.navigation_service.roadnetwork.application;

import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.listsegmentswithoutreliablelimit.ListSegmentsWithoutReliableLimit;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.listsegmentswithoutreliablelimit.ListSegmentsWithoutReliableLimitInput;
import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSegment;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.InvalidRoadDataException;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.UnreliableSegmentRepository;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ListSegmentsWithoutReliableLimitTest {

    private final UnreliableSegmentRepository repository = mock(UnreliableSegmentRepository.class);

    @Test
    void appliesRoadTypeFilterAndPagination() {
        RoadSegment segment = new RoadSegment(UUID.randomUUID(), UUID.randomUUID(), 1L,
                List.of(GeoPoint.of(3.8, 11.5), GeoPoint.of(3.81, 11.51)),
                RoadType.PRIMAIRE, "Route", false, null, Instant.parse("2026-12-29T20:00:00Z"));
        when(repository.findWithoutReliableLimit(RoadType.PRIMAIRE, 2, 10)).thenReturn(List.of(segment));
        when(repository.countWithoutReliableLimit(RoadType.PRIMAIRE)).thenReturn(21L);

        var result = new ListSegmentsWithoutReliableLimit(repository)
                .execute(new ListSegmentsWithoutReliableLimitInput(RoadType.PRIMAIRE, 2, 10));

        assertEquals(List.of(segment), result.segments());
        assertEquals(21, result.totalElements());
        verify(repository).findWithoutReliableLimit(RoadType.PRIMAIRE, 2, 10);
        verify(repository).countWithoutReliableLimit(RoadType.PRIMAIRE);
    }

    @Test
    void rejectsInvalidPagination() {
        assertThrows(InvalidRoadDataException.class,
                () -> new ListSegmentsWithoutReliableLimit(repository)
                        .execute(new ListSegmentsWithoutReliableLimitInput(null, 0, 101)));
    }
}