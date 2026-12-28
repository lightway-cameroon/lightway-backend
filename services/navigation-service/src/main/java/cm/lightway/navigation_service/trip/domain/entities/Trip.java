package cm.lightway.navigation_service.trip.domain.entities;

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
public class Trip {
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

    protected Trip() {
    }

    public Trip(UUID id, UUID clientTripId, UUID userId, Instant startedAt) {
        this.id = id;
        this.clientTripId = clientTripId;
        this.userId = userId;
        this.startedAt = startedAt;
        this.status = TripStatus.EN_COURS;
    }

    public UUID getId() { return id; }
    public UUID getClientTripId() { return clientTripId; }
    public UUID getUserId() { return userId; }
    public TripStatus getStatus() { return status; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getEndedAt() { return endedAt; }
    public Instant getLastPointReceivedAt() { return lastPointReceivedAt; }
    public int getPointCount() { return pointCount; }
    public double getDistanceM() { return distanceM; }
    public long getDurationS() { return durationS; }

    public void markPointReceived(Instant recordedAt) {
        lastPointReceivedAt = recordedAt;
        pointCount++;
    }

    public void end(Instant endedAt) {
        this.endedAt = endedAt;
        status = TripStatus.TERMINE;
        durationS = Math.max(0, endedAt.getEpochSecond() - startedAt.getEpochSecond());
    }

    public void cancel() {
        status = TripStatus.ANNULE;
    }
}
