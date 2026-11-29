package cm.lightway.utilisateurs.user.domain.exceptions;

import cm.lightway.utilisateurs.shared.domain.exception.DomainException;

public class ForbiddenOperationException extends DomainException {

    public static final String CODE = "FORBIDDEN_OPERATION";

    public ForbiddenOperationException(String message) {
        super(CODE, message);
    }
}
