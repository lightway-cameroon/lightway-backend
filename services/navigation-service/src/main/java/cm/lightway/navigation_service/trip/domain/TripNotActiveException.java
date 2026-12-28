package cm.lightway.navigation_service.trip.domain;

import cm.lightway.navigation_service.shared.domain.exception.DomainException;

public class TripNotActiveException extends DomainException {
    public TripNotActiveException() {
        super("TRIP_NOT_ACTIVE", "Le trajet n'est pas actif");
    }
}
