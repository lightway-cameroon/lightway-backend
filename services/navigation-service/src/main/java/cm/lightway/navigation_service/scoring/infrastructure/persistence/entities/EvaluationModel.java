package cm.lightway.navigation_service.scoring.infrastructure.persistence.entities;

import cm.lightway.navigation_service.scoring.domain.enums.EvaluationStatus;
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
@Table(name = "scoring_evaluation", uniqueConstraints = @UniqueConstraint(
        name = "uk_scoring_evaluation_trip_rules", columnNames = {"trip_id", "rules_version_id"}))
public class EvaluationModel {
    @Id
    @Column(name = "evaluation_id")
    private UUID id;
    @Column(name = "trip_id", nullable = false)
    private UUID tripId;
    @Column(name = "rules_version_id", nullable = false)
    private UUID rulesVersionId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EvaluationStatus status;
    @Column(name = "global_score")
    private Double globalScore;
    @Column(nullable = false)
    private double coverage;
    @Column(nullable = false)
    private int attempts;
    private String reason;
    @Column(name = "evaluated_at", nullable = false)
    private Instant evaluatedAt;

    public EvaluationModel() {
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getTripId() { return tripId; }
    public void setTripId(UUID tripId) { this.tripId = tripId; }
    public UUID getRulesVersionId() { return rulesVersionId; }
    public void setRulesVersionId(UUID rulesVersionId) { this.rulesVersionId = rulesVersionId; }
    public EvaluationStatus getStatus() { return status; }
    public void setStatus(EvaluationStatus status) { this.status = status; }
    public Double getGlobalScore() { return globalScore; }
    public void setGlobalScore(Double globalScore) { this.globalScore = globalScore; }
    public double getCoverage() { return coverage; }
    public void setCoverage(double coverage) { this.coverage = coverage; }
    public int getAttempts() { return attempts; }
    public void setAttempts(int attempts) { this.attempts = attempts; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public Instant getEvaluatedAt() { return evaluatedAt; }
    public void setEvaluatedAt(Instant evaluatedAt) { this.evaluatedAt = evaluatedAt; }
}
