package cm.lightway.navigation_service.trip.domain.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "trip_saved_destination")
public class SavedDestination {
    @Id
    @Column(name = "destination_id")
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private String label;

    private String name;
    private String address;
    private String placeType;

    @Column(nullable = false)
    private double latitude;

    @Column(nullable = false)
    private double longitude;

    @Column(name = "added_at", nullable = false)
    private Instant addedAt;

    protected SavedDestination() {
    }

    public SavedDestination(UUID id, UUID userId, String label, String name, String address,
                            String placeType, double latitude, double longitude) {
        this.id = id;
        this.userId = userId;
        this.label = label;
        this.name = name;
        this.address = address;
        this.placeType = placeType;
        this.latitude = latitude;
        this.longitude = longitude;
        this.addedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public String getLabel() { return label; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getPlaceType() { return placeType; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public Instant getAddedAt() { return addedAt; }
}
