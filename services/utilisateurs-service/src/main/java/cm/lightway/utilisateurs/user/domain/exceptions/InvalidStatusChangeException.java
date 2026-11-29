package cm.lightway.utilisateurs.user.domain.exceptions;

import cm.lightway.utilisateurs.shared.domain.exception.DomainException;

public class InvalidStatusChangeException extends DomainException {

    public static final String CODE = "INVALID_STATUS_CHANGE";

    public InvalidStatusChangeException(String message) {
        super(CODE, message);
    }
}
