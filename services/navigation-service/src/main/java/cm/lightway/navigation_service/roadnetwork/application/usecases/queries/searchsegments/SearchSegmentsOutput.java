package cm.lightway.navigation_service.roadnetwork.application.usecases.queries.searchsegments;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSegment;

import java.util.List;

public record SearchSegmentsOutput(
        List<SearchSegment> segments,
        long totalElements,
        int page,
        int size,
        boolean available) {

    public SearchSegmentsOutput {
        segments = List.copyOf(segments);
    }

    public record SearchSegment(RoadSegment segment, Integer activeOverrideKmh, Double distanceM) {
    }
}