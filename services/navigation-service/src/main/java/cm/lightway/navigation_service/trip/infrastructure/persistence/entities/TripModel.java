package cm.lightway.navigation_service.trip.infrastructure.persistence.entities;

import cm.lightway.navigation_service.trip.domain.enums.TripStatus;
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
@Table(name = "trip_trip", uniqueConstraints = @UniqueConstraint(
        name = "uk_trip_client_user", columnNames = {"client_trip_id", "user_id"}))
public class TripModel {
    @Id
    @Column(name = "trip_id")
    private UUID id;
    @Column(name = "client_trip_id")
    private UUID clientTripId;
    @Column(name = "user_id", nullable = false)
    private UUID userId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TripStatus status;
    @Column(name = "started_at", nullable = false)
    private Instant startedAt;
    @Column(name = "ended_at")
    private Instant endedAt;
    @Column(name = "last_point_received_at")
    private Instant lastPointReceivedAt;
    @Column(name = "point_count", nullable = false)
    private int pointCount;
    @Column(name = "distance_m", nullable = false)
    private double distanceM;
    @Column(name = "duration_s", nullable = false)
    private long durationS;

    public TripModel() {
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getClientTripId() { return clientTripId; }
    public void setClientTripId(UUID clientTripId) { this.clientTripId = clientTripId; }
    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public TripStatus getStatus() { return status; }
    public void setStatus(TripStatus status) { this.status = status; }
    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }
    public Instant getEndedAt() { return endedAt; }
    public void setEndedAt(Instant endedAt) { this.endedAt = endedAt; }
    public Instant getLastPointReceivedAt() { return lastPointReceivedAt; }
    public void setLastPointReceivedAt(Instant lastPointReceivedAt) { this.lastPointReceivedAt = lastPointReceivedAt; }
    public int getPointCount() { return pointCount; }
    public void setPointCount(int pointCount) { this.pointCount = pointCount; }
    public double getDistanceM() { return distanceM; }
    public void setDistanceM(double distanceM) { this.distanceM = distanceM; }
    public long getDurationS() { return durationS; }
    public void setDurationS(long durationS) { this.durationS = durationS; }
}
