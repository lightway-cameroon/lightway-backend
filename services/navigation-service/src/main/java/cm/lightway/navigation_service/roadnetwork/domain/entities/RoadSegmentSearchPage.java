package cm.lightway.navigation_service.roadnetwork.domain.entities;

import java.util.List;

public record RoadSegmentSearchPage(List<RoadSegment> segments, long totalElements) {

    public RoadSegmentSearchPage {
        segments = List.copyOf(segments);
    }
}