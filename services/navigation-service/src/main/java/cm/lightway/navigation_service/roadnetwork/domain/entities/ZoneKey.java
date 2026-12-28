package cm.lightway.navigation_service.roadnetwork.domain.entities;

import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public record ZoneKey(int latIndex, int lonIndex) {

    private static final BigDecimal CELL_SIZE = new BigDecimal("0.05");

    public static ZoneKey from(GeoPoint point) {
        return new ZoneKey(index(point.latitude()), index(point.longitude()));
    }

    public double south() {
        return BigDecimal.valueOf(latIndex).multiply(CELL_SIZE).doubleValue();
    }

    public double north() {
        return BigDecimal.valueOf((long) latIndex + 1).multiply(CELL_SIZE).doubleValue();
    }

    public double west() {
        return BigDecimal.valueOf(lonIndex).multiply(CELL_SIZE).doubleValue();
    }

    public double east() {
        return BigDecimal.valueOf((long) lonIndex + 1).multiply(CELL_SIZE).doubleValue();
    }

    public List<List<GeoPoint>> area() {
        return List.of(List.of(
                GeoPoint.of(south(), west()),
                GeoPoint.of(south(), east()),
                GeoPoint.of(Math.min(north(), 90.0), Math.min(east(), 180.0)),
                GeoPoint.of(Math.min(north(), 90.0), west())));
    }

    private static int index(double coordinate) {
        return BigDecimal.valueOf(coordinate)
                .divide(CELL_SIZE, 0, RoundingMode.FLOOR)
                .intValueExact();
    }
}
