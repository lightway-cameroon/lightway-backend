package cm.lightway.navigation_service.trip.domain.exceptions;

import cm.lightway.navigation_service.shared.domain.exception.DomainException;

public class DestinationNotFoundException extends DomainException {
    public DestinationNotFoundException() {
        super("DESTINATION_NOT_FOUND", "Destination introuvable");
    }
}
