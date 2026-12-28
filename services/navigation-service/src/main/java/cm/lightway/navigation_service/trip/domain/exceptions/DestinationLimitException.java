package cm.lightway.navigation_service.trip.domain.exceptions;

import cm.lightway.navigation_service.shared.domain.exception.DomainException;

public class DestinationLimitException extends DomainException {
    public DestinationLimitException() {
        super("DESTINATION_LIMIT_REACHED", "Le plafond de 50 destinations est atteint");
    }
}
