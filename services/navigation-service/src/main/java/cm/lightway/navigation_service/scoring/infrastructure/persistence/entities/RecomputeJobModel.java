package cm.lightway.navigation_service.scoring.infrastructure.persistence.entities;

import cm.lightway.navigation_service.scoring.domain.enums.RecomputeJobStatus;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "scoring_recompute_job")
public class RecomputeJobModel {

    @Id
    @Column(name = "recompute_job_id")
    private UUID id;

    @Column(name = "rules_version_id", nullable = false)
    private UUID rulesVersionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RecomputeJobStatus status;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "scoring_recompute_job_trip", joinColumns = @JoinColumn(name = "recompute_job_id"))
    @Column(name = "trip_id", nullable = false)
    @OrderColumn(name = "trip_order")
    private List<UUID> tripIds = new ArrayList<>();

    @Column(name = "total_trips", nullable = false)
    private int totalTrips;

    @Column(name = "processed_trips", nullable = false)
    private int processedTrips;

    @Column(name = "succeeded_trips", nullable = false)
    private int succeededTrips;

    @Column(name = "failed_trips", nullable = false)
    private int failedTrips;

    @Column(name = "requested_by", nullable = false)
    private UUID requestedBy;

    @Column(name = "requested_at", nullable = false)
    private Instant requestedAt;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "failure_reason", length = 1000)
    private String failureReason;

    public RecomputeJobModel() {
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getRulesVersionId() { return rulesVersionId; }
    public void setRulesVersionId(UUID rulesVersionId) { this.rulesVersionId = rulesVersionId; }
    public RecomputeJobStatus getStatus() { return status; }
    public void setStatus(RecomputeJobStatus status) { this.status = status; }
    public List<UUID> getTripIds() { return tripIds; }
    public void setTripIds(List<UUID> tripIds) { this.tripIds = tripIds; }
    public int getTotalTrips() { return totalTrips; }
    public void setTotalTrips(int totalTrips) { this.totalTrips = totalTrips; }
    public int getProcessedTrips() { return processedTrips; }
    public void setProcessedTrips(int processedTrips) { this.processedTrips = processedTrips; }
    public int getSucceededTrips() { return succeededTrips; }
    public void setSucceededTrips(int succeededTrips) { this.succeededTrips = succeededTrips; }
    public int getFailedTrips() { return failedTrips; }
    public void setFailedTrips(int failedTrips) { this.failedTrips = failedTrips; }
    public UUID getRequestedBy() { return requestedBy; }
    public void setRequestedBy(UUID requestedBy) { this.requestedBy = requestedBy; }
    public Instant getRequestedAt() { return requestedAt; }
    public void setRequestedAt(Instant requestedAt) { this.requestedAt = requestedAt; }
    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }
    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }
    public String getFailureReason() { return failureReason; }
    public void setFailureReason(String failureReason) { this.failureReason = failureReason; }
}
