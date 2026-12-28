package cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.entities;

import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.LinearRing;
import org.locationtech.jts.geom.Polygon;
import org.locationtech.jts.geom.PrecisionModel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

final class GeometryMapper {

    private static final GeometryFactory GEOMETRY_FACTORY = new GeometryFactory(new PrecisionModel(), 4326);

    private GeometryMapper() {
    }

    static Polygon toPolygon(List<List<GeoPoint>> rings) {
        LinearRing shell = toLinearRing(rings.getFirst());
        LinearRing[] holes = rings.stream()
                .skip(1)
                .map(GeometryMapper::toLinearRing)
                .toArray(LinearRing[]::new);
        return GEOMETRY_FACTORY.createPolygon(shell, holes);
    }

    static List<List<GeoPoint>> toGeoRings(Polygon polygon) {
        List<List<GeoPoint>> rings = new ArrayList<>();
        rings.add(toGeoPoints(polygon.getExteriorRing()));
        for (int i = 0; i < polygon.getNumInteriorRing(); i++) {
            rings.add(toGeoPoints(polygon.getInteriorRingN(i)));
        }
        return List.copyOf(rings);
    }

    static LineString toLineString(List<GeoPoint> points) {
        return GEOMETRY_FACTORY.createLineString(toCoordinates(points, false));
    }

    static List<GeoPoint> toGeoPoints(LineString lineString) {
        return Arrays.stream(lineString.getCoordinates())
                .map(coordinate -> GeoPoint.of(coordinate.y, coordinate.x))
                .toList();
    }

    private static LinearRing toLinearRing(List<GeoPoint> points) {
        return GEOMETRY_FACTORY.createLinearRing(toCoordinates(points, true));
    }

    private static Coordinate[] toCoordinates(List<GeoPoint> points, boolean closeRing) {
        List<Coordinate> coordinates = new ArrayList<>(points.stream()
                .map(point -> new Coordinate(point.longitude(), point.latitude()))
                .toList());
        if (closeRing && !samePosition(points.getFirst(), points.getLast())) {
            coordinates.add(new Coordinate(points.getFirst().longitude(), points.getFirst().latitude()));
        }
        return coordinates.toArray(Coordinate[]::new);
    }

    private static boolean samePosition(GeoPoint first, GeoPoint second) {
        return first.latitude() == second.latitude() && first.longitude() == second.longitude();
    }
}
