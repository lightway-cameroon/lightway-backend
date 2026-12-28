package cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.entities;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadZone;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadZoneStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.locationtech.jts.geom.Polygon;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "road_zone",
        uniqueConstraints = @UniqueConstraint(name = "uk_road_zone_cell", columnNames = {"lat_index", "lon_index"}),
        indexes = @Index(name = "idx_road_zone_status_expiry", columnList = "status, expires_at"))
public class RoadZoneModel {

    @Id
    private UUID id;

    @Column(name = "lat_index", nullable = false)
    private int latIndex;

    @Column(name = "lon_index", nullable = false)
    private int lonIndex;

    @Column(name = "area", nullable = false, columnDefinition = "geometry(Polygon,4326)")
    private Polygon area;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private RoadZoneStatus status;

    @Column(name = "fetched_at")
    private Instant fetchedAt;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "segment_count", nullable = false)
    private int segmentCount;

    protected RoadZoneModel() {
    }

    public RoadZoneModel(RoadZone zone) {
        this.id = zone.id();
        this.latIndex = zone.latIndex();
        this.lonIndex = zone.lonIndex();
        this.area = GeometryMapper.toPolygon(zone.area());
        this.status = zone.status();
        this.fetchedAt = zone.fetchedAt();
        this.expiresAt = zone.expiresAt();
        this.segmentCount = zone.segmentCount();
    }

    public RoadZone toDomain() {
        return new RoadZone(id, latIndex, lonIndex, GeometryMapper.toGeoRings(area), status, fetchedAt, expiresAt, segmentCount);
    }

    public UUID getId() {
        return id;
    }

    public int getLatIndex() {
        return latIndex;
    }

    public int getLonIndex() {
        return lonIndex;
    }
}