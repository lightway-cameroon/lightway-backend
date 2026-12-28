package cm.lightway.navigation_service.shared.domain.entities;

import cm.lightway.navigation_service.shared.domain.exception.InvalidPointException;

public record GeoPoint(double latitude, double longitude, Double headingDeg) {

    public GeoPoint {
        if (!Double.isFinite(latitude) || latitude < -90 || latitude > 90) {
            throw new InvalidPointException("La latitude doit être comprise entre -90 et 90");
        }
        if (!Double.isFinite(longitude) || longitude < -180 || longitude > 180) {
            throw new InvalidPointException("La longitude doit être comprise entre -180 et 180");
        }
        if (headingDeg != null && (!Double.isFinite(headingDeg) || headingDeg < 0 || headingDeg > 360)) {
            throw new InvalidPointException("Le cap doit être compris entre 0 et 360");
        }
    }

    public static GeoPoint of(double latitude, double longitude) {
        return new GeoPoint(latitude, longitude, null);
    }
}
