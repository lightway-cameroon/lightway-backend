package cm.lightway.navigation_service.trip.infrastructure.persistence.entities;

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
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "trip_point", uniqueConstraints = @UniqueConstraint(
        name = "uk_trip_point_seq", columnNames = {"trip_id", "seq"}))
public class TripPointModel {
    @Id
    @Column(name = "point_id")
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trip_id", nullable = false)
    private TripModel trip;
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
    private Map<String, Double> extras;

    public TripPointModel() {
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public TripModel getTrip() { return trip; }
    public void setTrip(TripModel trip) { this.trip = trip; }
    public int getSeq() { return seq; }
    public void setSeq(int seq) { this.seq = seq; }
    public Instant getRecordedAt() { return recordedAt; }
    public void setRecordedAt(Instant recordedAt) { this.recordedAt = recordedAt; }
    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public Double getSpeedKmh() { return speedKmh; }
    public void setSpeedKmh(Double speedKmh) { this.speedKmh = speedKmh; }
    public Double getAccuracyM() { return accuracyM; }
    public void setAccuracyM(Double accuracyM) { this.accuracyM = accuracyM; }
    public Double getHeadingDeg() { return headingDeg; }
    public void setHeadingDeg(Double headingDeg) { this.headingDeg = headingDeg; }
    public Map<String, Double> getExtras() { return extras; }
    public void setExtras(Map<String, Double> extras) { this.extras = extras; }
}
