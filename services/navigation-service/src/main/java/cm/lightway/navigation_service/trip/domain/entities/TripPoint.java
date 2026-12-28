package cm.lightway.navigation_service.trip.domain.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "trip_point", uniqueConstraints = @UniqueConstraint(
        name = "uk_trip_point_seq", columnNames = {"trip_id", "seq"}))
public class TripPoint {
    @Id
    @Column(name = "point_id")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    @Column(nullable = false)
    private int seq;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;

    @Column(nullable = false)
    private double latitude;

    @Column(nullable = false)
    private double longitude;

    @Column(name = "speed_kmh")
    private Double speedKmh;

    @Column(name = "accuracy_m")
    private Double accuracyM;

    @Column(name = "heading_deg")
    private Double headingDeg;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "json")
    private Map<String, Double> extras = new HashMap<>();

    protected TripPoint() {
    }

    public TripPoint(UUID id, Trip trip, int seq, Instant recordedAt, double latitude, double longitude,
                     Double speedKmh, Double accuracyM, Double headingDeg, Map<String, Double> extras) {
        this.id = id;
        this.trip = trip;
        this.seq = seq;
        this.recordedAt = recordedAt;
        this.latitude = latitude;
        this.longitude = longitude;
        this.speedKmh = speedKmh;
        this.accuracyM = accuracyM;
        this.headingDeg = headingDeg;
        this.extras = extras == null ? new HashMap<>() : new HashMap<>(extras);
    }

    public int getSeq() { return seq; }
    public Instant getRecordedAt() { return recordedAt; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public Double getSpeedKmh() { return speedKmh; }
    public Double getAccuracyM() { return accuracyM; }
    public Double getHeadingDeg() { return headingDeg; }
    public Map<String, Double> getExtras() { return Map.copyOf(extras); }
}
