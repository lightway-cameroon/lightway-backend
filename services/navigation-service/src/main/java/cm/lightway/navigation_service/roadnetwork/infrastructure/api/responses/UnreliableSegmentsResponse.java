package cm.lightway.navigation_service.roadnetwork.infrastructure.api.responses;

import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.listsegmentswithoutreliablelimit.ListSegmentsWithoutReliableLimitOutput;
import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSegment;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record UnreliableSegmentsResponse(
        List<Segment> segments,
        long totalElements,
        RoadType roadType,
        int page,
        int size) {

    public UnreliableSegmentsResponse {
        segments = List.copyOf(segments);
    }

    public static UnreliableSegmentsResponse from(ListSegmentsWithoutReliableLimitOutput output) {
        return new UnreliableSegmentsResponse(
                output.segments().stream().map(Segment::from).toList(), output.totalElements(),
                output.roadType(), output.page(), output.size());
    }

    public record Segment(
            UUID id,
            long osmWayId,
            RoadType roadType,
            String name,
            boolean oneWay,
            Instant fetchedAt,
            List<Point> geometry) {

        public Segment {
            geometry = List.copyOf(geometry);
        }

        private static Segment from(RoadSegment segment) {
            return new Segment(segment.id(), segment.osmWayId(), segment.roadType(), segment.name(),
                    segment.oneWay(), segment.fetchedAt(),
                    segment.geometry().stream().map(point -> new Point(point.latitude(), point.longitude())).toList());
        }
    }

    public record Point(double latitude, double longitude) {
    }
}