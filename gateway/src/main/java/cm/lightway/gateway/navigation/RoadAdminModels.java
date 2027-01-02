package cm.lightway.gateway.navigation;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public final class RoadAdminModels {
    private RoadAdminModels() {}

    public enum RoadType {
        AUTOROUTE,
        ROUTE_NATIONALE,
        PRIMAIRE,
        SECONDAIRE,
        TERTIAIRE,
        NON_CLASSEE,
        RESIDENTIELLE,
        ZONE_DE_RENCONTRE
    }

    public enum SpeedLimitImportFormat {
        CSV,
        GEOJSON
    }

    public record GeoPoint(double latitude, double longitude) {}

    public record RoadSegmentSummary(
        String id,
        long osmWayId,
        String name,
        RoadType roadType,
        boolean oneWay,
        Integer osmLimitKmh,
        Integer activeOverrideKmh,
        List<GeoPoint> geometry,
        Double distanceM) {}

    public record SearchSegmentsResult(
        List<RoadSegmentSummary> segments,
        long totalElements,
        int page,
        int size,
        boolean available) {}

    public record UnreliableSegment(
        String id,
        long osmWayId,
        RoadType roadType,
        String name,
        boolean oneWay,
        String fetchedAt,
        List<GeoPoint> geometry) {}

    public record UnreliableSegmentsResult(
        List<UnreliableSegment> segments,
        long totalElements,
        RoadType roadType,
        int page,
        int size) {}

    public record SpeedLimitOverride(
        String id,
        String segmentId,
        int limitKmh,
        boolean active,
        String reason,
        String createdBy,
        String createdAt) {}

    public record SpeedLimitOverridePage(
        List<SpeedLimitOverride> overrides,
        long totalElements,
        int page,
        int size) {}

    public record RoadDefaultLimit(
        RoadType roadType,
        int limitKmh,
        String updatedBy,
        String updatedAt) {}

    public record DefaultLimitListRest(List<RoadDefaultLimit> limits) {}

    public record CreateSpeedLimitOverrideInput(
        String segmentId,
        int limitKmh,
        String reason) {}

    public record UpdateSpeedLimitOverrideInput(
        int limitKmh,
        String reason) {}

    public record UpdateDefaultLimitInput(
        RoadType roadType,
        int limitKmh) {}

    public record ImportSpeedLimitsResponse(
        int imported,
        int rejected,
        List<ImportError> errors) {
        public record ImportError(
            @JsonProperty("ligne") int ligne,
            @JsonProperty("motif") String motif) {}
    }
}
