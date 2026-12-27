package cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.entities;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadDefaultLimit;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "road_default_limit")
public class RoadDefaultLimitModel {

    @Id
    @Enumerated(EnumType.STRING)
    @Column(name = "road_type", length = 40)
    private RoadType roadType;

    @Column(name = "limit_kmh", nullable = false)
    private Integer limitKmh;

    @Column(name = "updated_by", nullable = false)
    private UUID updatedBy;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected RoadDefaultLimitModel() {
    }

    public RoadDefaultLimitModel(RoadDefaultLimit limit) {
        this.roadType = limit.roadType();
        this.limitKmh = limit.limitKmh();
        this.updatedBy = limit.updatedBy();
        this.updatedAt = limit.updatedAt();
    }

    public RoadDefaultLimit toDomain() {
        return new RoadDefaultLimit(roadType, limitKmh, updatedBy, updatedAt);
    }
}