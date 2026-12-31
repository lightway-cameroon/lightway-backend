package cm.lightway.navigation_service.scoring.infrastructure.persistence.entities;

import cm.lightway.navigation_service.scoring.domain.enums.RulesVersionStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "scoring_rules_version", uniqueConstraints = @UniqueConstraint(
        name = "uk_scoring_rules_version_number", columnNames = "version_number"))
public class RulesVersionModel {
    @Id
    @Column(name = "rules_version_id")
    private UUID id;
    @Column(name = "version_number", nullable = false)
    private int versionNumber;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RulesVersionStatus status;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(name = "activated_at")
    private Instant activatedAt;

    public RulesVersionModel() {
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public int getVersionNumber() { return versionNumber; }
    public void setVersionNumber(int versionNumber) { this.versionNumber = versionNumber; }
    public RulesVersionStatus getStatus() { return status; }
    public void setStatus(RulesVersionStatus status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getActivatedAt() { return activatedAt; }
    public void setActivatedAt(Instant activatedAt) { this.activatedAt = activatedAt; }
}
