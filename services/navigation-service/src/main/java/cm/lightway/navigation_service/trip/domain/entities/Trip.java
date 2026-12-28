package cm.lightway.navigation_service.trip.domain.entities;

import cm.lightway.navigation_service.trip.domain.enums.TripStatus;

import java.time.Instant;
import java.util.UUID;

public class Trip {
    private UUID id;
    private UUID clientTripId;
    private UUID userId;
    private TripStatus status;
    private Instant startedAt;
    private Instant endedAt;
    private Instant lastPointReceivedAt;
    private int pointCount;
    private double distanceM;
    private long durationS;

    public Trip(UUID id, UUID clientTripId, UUID userId, Instant startedAt) {
        this.id = id;
        this.clientTripId = clientTripId;
        this.userId = userId;
        this.startedAt = startedAt;
        this.status = TripStatus.EN_COURS;
    }

    public static Trip restore(UUID id, UUID clientTripId, UUID userId, TripStatus status,
                               Instant startedAt, Instant endedAt, Instant lastPointReceivedAt,
                               int pointCount, double distanceM, long durationS) {
        Trip trip = new Trip(id, clientTripId, userId, startedAt);
        trip.status = status;
        trip.endedAt = endedAt;
        trip.lastPointReceivedAt = lastPointReceivedAt;
        trip.pointCount = pointCount;
        trip.distanceM = distanceM;
        trip.durationS = durationS;
        return trip;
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
