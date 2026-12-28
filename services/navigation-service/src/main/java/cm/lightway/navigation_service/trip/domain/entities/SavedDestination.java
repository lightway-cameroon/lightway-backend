package cm.lightway.navigation_service.trip.domain.entities;

import java.time.Instant;
import java.util.UUID;

public class SavedDestination {
    private UUID id;
    private UUID userId;
    private String label;
    private String name;
    private String address;
    private String placeType;
    private double latitude;
    private double longitude;
    private Instant addedAt;

    public SavedDestination(UUID id, UUID userId, String label, String name, String address,
                            String placeType, double latitude, double longitude) {
        this(id, userId, label, name, address, placeType, latitude, longitude, Instant.now());
    }

    public SavedDestination(UUID id, UUID userId, String label, String name, String address,
                            String placeType, double latitude, double longitude, Instant addedAt) {
        this.id = id;
        this.userId = userId;
        this.label = label;
        this.name = name;
        this.address = address;
        this.placeType = placeType;
        this.latitude = latitude;
        this.longitude = longitude;
        this.addedAt = addedAt;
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
