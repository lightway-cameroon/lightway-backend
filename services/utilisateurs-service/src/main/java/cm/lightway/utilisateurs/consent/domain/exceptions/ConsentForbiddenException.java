package cm.lightway.utilisateurs.consent.domain.exceptions;

import cm.lightway.utilisateurs.shared.domain.exception.DomainException;

public class ConsentForbiddenException extends DomainException {

    public static final String CODE = "FORBIDDEN_OPERATION";

    public ConsentForbiddenException() {
        super(CODE, "Le consentement est réservé à un conducteur actif");
    }
}
