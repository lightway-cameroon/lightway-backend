package cm.lightway.navigation_service.roadnetwork.application.usecases.queries.listsegmentswithoutreliablelimit;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSegment;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;

import java.util.List;

public record ListSegmentsWithoutReliableLimitOutput(
        List<RoadSegment> segments,
        long totalElements,
        RoadType roadType,
        int page,
        int size) {

    public ListSegmentsWithoutReliableLimitOutput {
        segments = List.copyOf(segments);
    }
}