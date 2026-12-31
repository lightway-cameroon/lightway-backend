package cm.lightway.navigation_service.roadnetwork.infrastructure.api.responses;

import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.searchsegments.SearchSegmentsOutput;
import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSegment;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;
import java.util.UUID;

public record SearchSegmentsResponse(
        List<Segment> segments,
        long totalElements,
        int page,
        int size,
        boolean available) {

    public SearchSegmentsResponse {
        segments = List.copyOf(segments);
    }

    public static SearchSegmentsResponse from(SearchSegmentsOutput output) {
        return new SearchSegmentsResponse(
                output.segments().stream().map(Segment::from).toList(),
                output.totalElements(), output.page(), output.size(), output.available());
    }

    public record Segment(
            UUID id,
            long osmWayId,
            String name,
            RoadType roadType,
            boolean oneWay,
            Integer osmLimitKmh,
            Integer activeOverrideKmh,
            List<Point> geometry,
            @JsonInclude(JsonInclude.Include.NON_NULL)
            Double distanceM) {

        public Segment {
            geometry = List.copyOf(geometry);
        }

        private static Segment from(SearchSegmentsOutput.SearchSegment result) {
            RoadSegment segment = result.segment();
            return new Segment(
                    segment.id(), segment.osmWayId(), segment.name(), segment.roadType(), segment.oneWay(),
                    segment.osmLimitKmh(), result.activeOverrideKmh(),
                    segment.geometry().stream().map(point -> new Point(point.latitude(), point.longitude())).toList(),
                    result.distanceM());
        }
    }

    public record Point(double latitude, double longitude) {
    }
}