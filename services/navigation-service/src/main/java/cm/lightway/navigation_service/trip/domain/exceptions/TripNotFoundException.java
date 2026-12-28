package cm.lightway.navigation_service.trip.domain.exceptions;

import cm.lightway.navigation_service.shared.domain.exception.DomainException;

public class TripNotFoundException extends DomainException {
    public TripNotFoundException() {
        super("TRIP_NOT_FOUND", "Trajet introuvable");
    }
}
