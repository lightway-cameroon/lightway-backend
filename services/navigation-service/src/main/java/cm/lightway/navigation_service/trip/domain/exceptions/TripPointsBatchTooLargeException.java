package cm.lightway.navigation_service.trip.domain.exceptions;

import cm.lightway.navigation_service.shared.domain.exception.DomainException;

public class TripPointsBatchTooLargeException extends DomainException {
    public TripPointsBatchTooLargeException(int size, int max) {
        super("BATCH_TOO_LARGE",
                "Un lot contient au plus " + max + " positions (reçu : " + size + ")");
    }
}
