package cm.lightway.navigation_service.roadnetwork.domain.exceptions;

import cm.lightway.navigation_service.shared.domain.exception.DomainException;

public class BatchTooLargeException extends DomainException {

    public static final String CODE = "BATCH_TOO_LARGE";

    public BatchTooLargeException(int size, int max) {
        super(CODE, "Un lot contient au plus " + max + " positions (reçu : " + size + ")");
    }
}
