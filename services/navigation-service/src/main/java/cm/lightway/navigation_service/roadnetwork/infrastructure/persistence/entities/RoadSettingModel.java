package cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.entities;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSetting;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "road_setting")
public class RoadSettingModel {

    @Id
    @Column(name = "key", length = 100)
    private String key;

    @Column(name = "value", nullable = false)
    private String value;

    @Column(name = "updated_by", nullable = false)
    private UUID updatedBy;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected RoadSettingModel() {
    }

    public RoadSettingModel(RoadSetting setting) {
        this.key = setting.key();
        this.value = setting.value();
        this.updatedBy = setting.updatedBy();
        this.updatedAt = setting.updatedAt();
    }

    public RoadSetting toDomain() {
        return new RoadSetting(key, value, updatedBy, updatedAt);
    }
}