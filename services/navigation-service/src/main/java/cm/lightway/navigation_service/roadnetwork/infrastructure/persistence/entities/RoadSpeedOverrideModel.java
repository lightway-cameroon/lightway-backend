package cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.entities;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSpeedOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "road_speed_override", indexes = @Index(name = "idx_road_speed_override_segment_active", columnList = "segment_id, active"))
public class RoadSpeedOverrideModel {

    @Id
    private UUID id;

    @Column(name = "segment_id", nullable = false)
    private UUID segmentId;

    @Column(name = "limit_kmh", nullable = false)
    private Integer limitKmh;

    @Column(name = "active", nullable = false)
    private boolean active;

    @Column(name = "reason", length = 500)
    private String reason;

    @Column(name = "created_by", nullable = false)
    private UUID createdBy;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected RoadSpeedOverrideModel() {
    }

    public RoadSpeedOverrideModel(RoadSpeedOverride override) {
        this.id = override.id();
        this.segmentId = override.segmentId();
        this.limitKmh = override.limitKmh();
        this.active = override.active();
        this.reason = override.reason();
        this.createdBy = override.createdBy();
        this.createdAt = override.createdAt();
    }

    public RoadSpeedOverride toDomain() {
        return new RoadSpeedOverride(id, segmentId, limitKmh, active, reason, createdBy, createdAt);
    }

    public UUID getId() {
        return id;
    }
}