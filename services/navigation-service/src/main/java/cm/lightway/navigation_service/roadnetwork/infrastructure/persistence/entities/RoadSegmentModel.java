package cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.entities;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSegment;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import org.locationtech.jts.geom.LineString;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "road_segment", indexes = @Index(name = "idx_road_segment_zone_id", columnList = "zone_id"))
public class RoadSegmentModel {

    @Id
    private UUID id;

    @Column(name = "zone_id", nullable = false)
    private UUID zoneId;

    @Column(name = "osm_way_id", nullable = false)
    private long osmWayId;

    @Column(name = "geometry", nullable = false, columnDefinition = "geometry(LineString,4326)")
    private LineString geometry;

    @Enumerated(EnumType.STRING)
    @Column(name = "road_type", nullable = false, length = 40)
    private RoadType roadType;

    @Column(name = "name")
    private String name;

    @Column(name = "one_way", nullable = false)
    private boolean oneWay;

    @Column(name = "osm_limit_kmh")
    private Integer osmLimitKmh;

    @Column(name = "fetched_at")
    private Instant fetchedAt;

    protected RoadSegmentModel() {
    }

    public RoadSegmentModel(RoadSegment segment) {
        this.id = segment.id();
        this.zoneId = segment.zoneId();
        this.osmWayId = segment.osmWayId();
        this.geometry = GeometryMapper.toLineString(segment.geometry());
        this.roadType = segment.roadType();
        this.name = segment.name();
        this.oneWay = segment.oneWay();
        this.osmLimitKmh = segment.osmLimitKmh();
        this.fetchedAt = segment.fetchedAt();
    }

    public RoadSegment toDomain() {
        return new RoadSegment(
                id,
                zoneId,
                osmWayId,
                GeometryMapper.toGeoPoints(geometry),
                roadType,
                name,
                oneWay,
                osmLimitKmh,
                fetchedAt);
    }

    public UUID getId() {
        return id;
    }
}