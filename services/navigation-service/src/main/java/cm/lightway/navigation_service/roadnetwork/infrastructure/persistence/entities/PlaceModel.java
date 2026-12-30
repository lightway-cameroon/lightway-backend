package cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.entities;

import cm.lightway.navigation_service.roadnetwork.domain.entities.Place;
import cm.lightway.navigation_service.roadnetwork.domain.enums.PlaceType;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "place",
        uniqueConstraints = @UniqueConstraint(name = "uk_place_osm_key", columnNames = {"osm_type", "osm_id"}),
        indexes = @Index(name = "idx_place_expires_at", columnList = "expires_at"))
public class PlaceModel {

    private static final GeometryFactory GEOMETRY_FACTORY = new GeometryFactory(new PrecisionModel(), 4326);

    @Id
    private UUID id;

    @Column(name = "osm_type", nullable = false, length = 20)
    private String osmType;

    @Column(name = "osm_id", nullable = false)
    private long osmId;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "address", length = 1000)
    private String address;

    @Enumerated(EnumType.STRING)
    @Column(name = "place_type", nullable = false, length = 40)
    private PlaceType type;

    @Column(name = "position", nullable = false, columnDefinition = "geometry(Point,4326)")
    private Point position;

    @Column(name = "loaded_at", nullable = false)
    private Instant loadedAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    protected PlaceModel() {
    }

    public PlaceModel(Place place) {
        this.id = place.id();
        this.osmType = place.osmType();
        this.osmId = place.osmId();
        this.name = place.name();
        this.address = place.address();
        this.type = place.type();
        this.position = GEOMETRY_FACTORY.createPoint(
                new Coordinate(place.position().longitude(), place.position().latitude()));
        this.loadedAt = place.loadedAt();
        this.expiresAt = place.expiresAt();
    }

    public Place toDomain() {
        return new Place(
                id,
                osmType,
                osmId,
                name,
                address,
                type,
                GeoPoint.of(position.getY(), position.getX()),
                loadedAt,
                expiresAt);
    }
}