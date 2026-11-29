package cm.lightway.utilisateurs.consent.domain.exceptions;

import cm.lightway.utilisateurs.shared.domain.exception.DomainException;

public class SubjectNotFoundException extends DomainException {

    public static final String CODE = "USER_NOT_FOUND";

    public SubjectNotFoundException() {
        super(CODE, "Utilisateur introuvable");
    }
}
